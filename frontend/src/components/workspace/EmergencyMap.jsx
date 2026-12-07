import { MapContainer, Marker, TileLayer } from "react-leaflet";
import L from "leaflet";
import "leaflet/dist/leaflet.css";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";

const markerIcon = L.divIcon({
  className: "serms-map-marker",
  html: '<span class="serms-map-marker-dot"></span>',
  iconSize: [24, 24],
  iconAnchor: [12, 12],
});

function EmergencyMap({ latitude, longitude, title }) {
  const { t } = usePreferences();
  if (latitude == null || longitude == null) return <p className="dashboard-empty-state">{t("workspace.locationUnavailable")}</p>;
  return (
    <div className="workspace-emergency-map" aria-label={title}>
      <MapContainer center={[latitude, longitude]} zoom={12} scrollWheelZoom={false} className="serms-map-view">
        <TileLayer attribution='&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noreferrer">OpenStreetMap contributors</a>' url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
        <Marker position={[latitude, longitude]} icon={markerIcon} />
      </MapContainer>
    </div>
  );
}

export default EmergencyMap;
