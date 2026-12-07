import { useEffect, useMemo, useState } from "react";
import { MapContainer, Marker, TileLayer, useMap, useMapEvents } from "react-leaflet";
import L from "leaflet";
import "leaflet/dist/leaflet.css";
import { AlertCircle, MapPin, Search, X } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";

const BANGLADESH_CENTER = [23.685, 90.3563];
const markerIcon = L.divIcon({
  className: "serms-map-marker",
  html: '<span class="serms-map-marker-dot"></span>',
  iconSize: [24, 24],
  iconAnchor: [12, 12],
});

function PointPicker({ onPick }) {
  useMapEvents({ click: (event) => onPick([event.latlng.lat, event.latlng.lng], "") });
  return null;
}

function RecenterMap({ center, zoom }) {
  const map = useMap();
  useEffect(() => { map.setView(center, zoom); }, [center, zoom, map]);
  return null;
}

function InvalidateMapSize() {
  const map = useMap();
  useEffect(() => {
    const frame = window.requestAnimationFrame(() => map.invalidateSize({ pan: false }));
    const container = map.getContainer();
    const observer = typeof ResizeObserver === "undefined" ? null : new ResizeObserver(() => map.invalidateSize({ pan: false }));
    observer?.observe(container);
    return () => {
      window.cancelAnimationFrame(frame);
      observer?.disconnect();
    };
  }, [map]);
  return null;
}

function MapLocationPicker({ session, location, latitude, longitude, onConfirm }) {
  const { t, language } = usePreferences();
  const initialPoint = latitude != null && longitude != null ? [latitude, longitude] : null;
  const [point, setPoint] = useState(initialPoint);
  const [knownAddress, setKnownAddress] = useState(location || "");
  const [query, setQuery] = useState("");
  const [results, setResults] = useState([]);
  const [searched, setSearched] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    function closeOnEscape(event) {
      if (event.key === "Escape") onConfirm(null);
    }
    window.addEventListener("keydown", closeOnEscape);
    return () => window.removeEventListener("keydown", closeOnEscape);
  }, [onConfirm]);

  const position = useMemo(() => point || BANGLADESH_CENTER, [point]);

  async function searchPlaces(event) {
    event.preventDefault();
    if (query.trim().length < 3) return;
    setBusy(true);
    setError("");
    setResults([]);
    setSearched(false);
    try {
      const params = new URLSearchParams({ query: query.trim(), language });
      const matches = await sermsApi.get(`/api/geocoding/search?${params}`, session.accessToken);
      setResults(matches);
      setSearched(true);
    } catch (requestError) {
      setError(requestError.status === 429 ? t("workspace.mapRateLimit") : t("workspace.mapUnavailable"));
    } finally {
      setBusy(false);
    }
  }

  async function confirmPoint() {
    if (!point) {
      setError(t("workspace.mapChoosePoint"));
      return;
    }
    setBusy(true);
    setError("");
    try {
      const place = knownAddress
        ? { displayName: knownAddress }
        : await sermsApi.get(`/api/geocoding/reverse?${new URLSearchParams({ latitude: point[0], longitude: point[1], language })}`, session.accessToken);
      let administrativeAddress = null;
      try {
        const params = new URLSearchParams({ latitude: String(point[0]), longitude: String(point[1]) });
        administrativeAddress = await sermsApi.get(`/api/locations/resolve?${params}`, session.accessToken);
      } catch {
        // Address and coordinates remain usable if the optional administrative boundary service is unavailable.
      }
      onConfirm({ location: place.displayName.slice(0, 300), latitude: point[0], longitude: point[1], administrativeAddress, fallback: Boolean(place.fallback) });
    } catch (requestError) {
      setError(t(requestError?.code === "LOCATION_OUTSIDE_BANGLADESH" ? "workspace.gpsOutsideBangladesh" : "workspace.mapAddressFailed"));
    } finally {
      setBusy(false);
    }
  }

  function chooseResult(result) {
    setPoint([result.latitude, result.longitude]);
    setKnownAddress(result.displayName);
    setResults([]);
    setSearched(false);
  }

  return (
    <div className="map-picker-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) onConfirm(null); }}>
      <section className="map-picker-dialog" role="dialog" aria-modal="true" aria-labelledby="mapPickerTitle">
        <header className="map-picker-header"><div><span className="auth-eyebrow"><MapPin size={14} />SERMS</span><h2 id="mapPickerTitle">{t("workspace.mapTitle")}</h2></div><button type="button" className="map-picker-close" aria-label={t("workspace.closeMap")} onClick={() => onConfirm(null)}><X size={19} /></button></header>
        <form className="map-picker-search" onSubmit={searchPlaces}>
          <input value={query} onChange={(event) => { setQuery(event.target.value); setResults([]); setSearched(false); }} placeholder={t("workspace.mapSearchPlaceholder")} aria-label={t("workspace.mapSearchPlaceholder")} />
          <button type="submit" className="workspace-primary-action" disabled={busy || query.trim().length < 3}><Search size={15} />{t("workspace.searchMap")}</button>
        </form>
        {results.length > 0 && <ul className="map-picker-results">{results.map((result, index) => <li key={`${result.latitude}-${result.longitude}-${index}`}><button type="button" onClick={() => chooseResult(result)}>{result.displayName}</button></li>)}</ul>}
        {searched && results.length === 0 && !error && <p className="dashboard-empty-state">{t("workspace.mapNoResults")}</p>}
        {error && <p className="auth-alert is-error" role="alert"><AlertCircle size={16} />{error}</p>}
        <div className="map-picker-canvas">
          <MapContainer center={position} zoom={point ? 12 : 7} scrollWheelZoom className="serms-map-view">
            <TileLayer attribution='&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noreferrer">OpenStreetMap contributors</a>' url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
            <RecenterMap center={position} zoom={point ? 12 : 7} />
            <InvalidateMapSize />
            <PointPicker onPick={(next, address) => { setPoint(next); setKnownAddress(address); }} />
            {point && <Marker position={point} icon={markerIcon} draggable eventHandlers={{ dragend: (event) => { const next = event.target.getLatLng(); setPoint([next.lat, next.lng]); setKnownAddress(""); } }} />}
          </MapContainer>
        </div>
        <p className="map-picker-hint">{t("workspace.mapHint")}</p>
        {point && <p className="map-picker-coordinates">{point[0].toFixed(5)}, {point[1].toFixed(5)}</p>}
        <footer className="map-picker-actions"><button type="button" className="workspace-secondary-action" onClick={() => onConfirm(null)}>{t("workspace.cancel")}</button><button type="button" className="workspace-primary-action" onClick={confirmPoint} disabled={busy || !point}>{t(busy ? "workspace.loading" : "workspace.confirmLocation")}</button></footer>
      </section>
    </div>
  );
}

export default MapLocationPicker;
