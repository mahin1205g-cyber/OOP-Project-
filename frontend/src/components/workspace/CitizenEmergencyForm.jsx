import { useRef, useState } from "react";
import { AlertCircle, CheckCircle2, Crosshair, MapPin, Phone, Send } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import Icon from "../Icon.jsx";
import AuthTextField from "../auth/AuthTextField.jsx";
import BangladeshLocationFields from "./BangladeshLocationFields.jsx";
import MapLocationPicker from "./MapLocationPicker.jsx";
import { workspaceErrorText } from "./workspaceErrorText.js";

const categories = ["FLOOD", "FIRE", "CYCLONE", "EARTHQUAKE", "OTHER"];
const emptyAddress = () => ({
  division: "",
  district: "",
  administrativeArea: "",
  subAdministrativeArea: "",
  ward: "",
  locality: "",
  landmark: "",
});

function createSubmissionKey() {
  if (globalThis.crypto?.randomUUID) return globalThis.crypto.randomUUID();
  if (!globalThis.crypto?.getRandomValues) return "";
  const bytes = new Uint8Array(16);
  globalThis.crypto.getRandomValues(bytes);
  bytes[6] = (bytes[6] & 0x0f) | 0x40;
  bytes[8] = (bytes[8] & 0x3f) | 0x80;
  const hex = [...bytes].map((byte) => byte.toString(16).padStart(2, "0")).join("");
  return `${hex.slice(0, 8)}-${hex.slice(8, 12)}-${hex.slice(12, 16)}-${hex.slice(16, 20)}-${hex.slice(20)}`;
}

function readSubmissionKey(storageKey) {
  try {
    const saved = window.sessionStorage.getItem(storageKey);
    if (saved) return saved;
  } catch {
    // A fresh key is still generated if browser storage is unavailable.
  }
  const created = createSubmissionKey();
  try {
    if (created) window.sessionStorage.setItem(storageKey, created);
  } catch {
    // The backend still validates the generated key when storage is unavailable.
  }
  return created;
}

function persistSubmissionKey(storageKey, key) {
  try {
    window.sessionStorage.setItem(storageKey, key);
  } catch {
    // The current form state retains the key for this page session.
  }
}

function addressFrom(incoming) {
  const address = emptyAddress();
  Object.entries(incoming || {}).forEach(([key, value]) => {
    if (key in address && typeof value === "string" && value.trim()) address[key] = value.trim();
  });
  return address;
}

function CitizenEmergencyForm({ session, onSubmitted }) {
  const { t, language } = usePreferences();
  const storageKey = `serms-emergency-submission:${session.user?.username || session.user?.id || "current"}`;
  const [submissionKey, setSubmissionKey] = useState(() => readSubmissionKey(storageKey));
  const submittingRef = useRef(false);
  const [values, setValues] = useState({
    title: "", description: "", category: "", location: "", latitude: null, longitude: null,
    contactNumber: "", administrativeAddress: emptyAddress(),
  });
  const [loading, setLoading] = useState(false);
  const [gpsLoading, setGpsLoading] = useState(false);
  const [gpsMessage, setGpsMessage] = useState("");
  const [addressNotice, setAddressNotice] = useState("");
  const [error, setError] = useState("");
  const [submitted, setSubmitted] = useState(false);
  const [submittedId, setSubmittedId] = useState(null);
  const [mapOpen, setMapOpen] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    if (submittingRef.current) return;
    if (!submissionKey) {
      setError(t("workspace.secureSubmissionUnavailable"));
      return;
    }
    submittingRef.current = true;
    setLoading(true);
    setError("");
    setSubmitted(false);
    try {
      const created = await sermsApi.post("/api/citizen/emergencies", { ...values, submissionKey }, session.accessToken);
      setSubmitted(true);
      setSubmittedId(created.id);
      setValues({
        title: "", description: "", category: "", location: "", latitude: null, longitude: null,
        contactNumber: "", administrativeAddress: emptyAddress(),
      });
      const nextKey = createSubmissionKey();
      setSubmissionKey(nextKey);
      persistSubmissionKey(storageKey, nextKey);
      onSubmitted?.();
    } catch (requestError) {
      if (requestError?.code === "SUBMISSION_KEY_CONFLICT") {
        const nextKey = createSubmissionKey();
        setSubmissionKey(nextKey);
        persistSubmissionKey(storageKey, nextKey);
      }
      const fieldMessages = Object.entries(requestError?.fieldErrors || {})
        .map(([field, message]) => `${field}: ${message}`);
      setError([workspaceErrorText(requestError, t, "reportFailed"), ...fieldMessages].join(" "));
    } finally {
      submittingRef.current = false;
      setLoading(false);
    }
  }

  async function detectCurrentLocation() {
    setGpsMessage("");
    setAddressNotice("");
    if (!navigator.geolocation) {
      setGpsMessage("gpsUnavailable");
      return;
    }
    setGpsLoading(true);
    setError("");
    try {
      navigator.geolocation.getCurrentPosition(async ({ coords }) => {
        const point = { latitude: coords.latitude, longitude: coords.longitude };
        let addressText = "";
        let locationKey = "gpsDetected";
        let administrativeAddress = {};
        try {
          const reverseParams = new URLSearchParams({
            latitude: String(point.latitude),
            longitude: String(point.longitude),
            language,
          });
          const reverse = await sermsApi.get(`/api/geocoding/reverse?${reverseParams}`, session.accessToken);
          addressText = reverse.displayName?.slice(0, 300) || "";
          if (reverse.fallback) locationKey = "gpsApproximateAddress";
          else if (!addressText) locationKey = "gpsAddressFailed";
        } catch (reverseError) {
          if (reverseError?.code === "LOCATION_OUTSIDE_BANGLADESH") {
            setGpsMessage("gpsOutsideBangladesh");
            setGpsLoading(false);
            return;
          }
          locationKey = "gpsAddressFailed";
        }
        try {
          const locationParams = new URLSearchParams({
            latitude: String(point.latitude),
            longitude: String(point.longitude),
          });
          administrativeAddress = await sermsApi.get(`/api/locations/resolve?${locationParams}`, session.accessToken) || {};
        } catch {
          if (locationKey === "gpsDetected") locationKey = "gpsAdministrativeAreaUnavailable";
        }
        setValues((current) => ({
          ...current,
          latitude: point.latitude,
          longitude: point.longitude,
          location: addressText,
          administrativeAddress: addressFrom(administrativeAddress),
        }));
        setGpsMessage(locationKey);
        setGpsLoading(false);
      }, (positionError) => {
        const messageKey = positionError.code === 1
          ? "gpsPermissionDenied"
          : positionError.code === 2
            ? "gpsPositionUnavailable"
            : positionError.code === 3
              ? "gpsTimeout"
              : "gpsUnavailable";
        setGpsMessage(messageKey);
        setGpsLoading(false);
      }, { enableHighAccuracy: true, timeout: 15_000, maximumAge: 0 });
    } catch {
      setGpsMessage("gpsUnavailable");
      setGpsLoading(false);
    }
  }

  function changeAdministrativeAddress(administrativeAddress) {
    setAddressNotice("");
    setValues((current) => ({ ...current, administrativeAddress, location: "", latitude: null, longitude: null }));
  }

  return (
    <section className="workspace-panel citizen-emergency-page animate-rise-in">
      <header className="workspace-panel-heading"><span className="auth-eyebrow">SERMS</span><h1>{t("nav.reportEmergency")}</h1></header>
      <form className="workspace-form" onSubmit={handleSubmit}>
        {error && <p className="auth-alert is-error" role="alert"><AlertCircle size={17} />{error}</p>}
        {submitted && <p className="auth-alert is-success" role="status"><CheckCircle2 size={17} />{t("workspace.reportCreated")} #{submittedId}</p>}
        <AuthTextField id="emergencyTitle" label={t("workspace.reportTitle")} Icon={Send} value={values.title} onChange={(event) => setValues((current) => ({ ...current, title: event.target.value }))} maxLength={140} />
        <div className="auth-field">
          <label htmlFor="emergencyCategory">{t("workspace.category")}</label>
          <div className="auth-input-wrap">
            <Icon name="other" size={17} className="auth-field-icon" />
            <select id="emergencyCategory" value={values.category} onChange={(event) => setValues((current) => ({ ...current, category: event.target.value }))} required>
              <option value="">{t("workspace.selectCategory")}</option>
              {categories.map((category) => <option key={category} value={category}>{t(`workspace.categories.${category}`)}</option>)}
            </select>
          </div>
        </div>
        <div className="auth-field workspace-textarea-field">
          <label htmlFor="emergencyDescription">{t("workspace.description")}</label>
          <textarea id="emergencyDescription" value={values.description} onChange={(event) => setValues((current) => ({ ...current, description: event.target.value }))} maxLength={4000} required rows={4} />
        </div>

        <AuthTextField
          id="emergencyContactNumber"
          label={t("workspace.contactNumber")}
          Icon={Phone}
          value={values.contactNumber}
          onChange={(event) => setValues((current) => ({ ...current, contactNumber: event.target.value }))}
          autoComplete="tel"
          inputMode="tel"
          maxLength={14}
          pattern="(?:01[0-9]{9}|\+8801[0-9]{9})"
          title={t("workspace.contactNumberHint")}
          hint={t("workspace.contactNumberHint")}
        />

        <BangladeshLocationFields session={session} value={values.administrativeAddress} onChange={changeAdministrativeAddress} />

        <div className="workspace-location-field">
          <span className="workspace-location-label">{t("workspace.gpsLocation")}</span>
          <button type="button" className="workspace-secondary-action workspace-gps-action" onClick={detectCurrentLocation} disabled={gpsLoading}>
            <Crosshair size={16} aria-hidden="true" />{t(gpsLoading ? "workspace.gpsDetecting" : "workspace.detectCurrentLocation")}
          </button>
          <p className="workspace-location-help">{t("workspace.gpsPermissionHint")}</p>
          {gpsMessage && <p className={`workspace-gps-message${gpsMessage === "gpsDetected" ? " is-success" : ["gpsApproximateAddress", "gpsAdministrativeAreaUnavailable"].includes(gpsMessage) ? " is-warning" : " is-error"}`} role="status">{t(`workspace.${gpsMessage}`)}</p>}
        </div>

        <div className="workspace-location-field">
          <AuthTextField
            id="emergencyLocation"
            label={t("workspace.fullAddress")}
            Icon={MapPin}
            value={values.location}
            onChange={(event) => { setAddressNotice(""); setValues((current) => ({ ...current, location: event.target.value, latitude: null, longitude: null })); }}
            maxLength={300}
            hint={t("workspace.fullAddressHint")}
          />
          {addressNotice && <p className="workspace-gps-message is-warning" role="status">{t(`workspace.${addressNotice}`)}</p>}
          <button type="button" className="workspace-secondary-action workspace-map-open" onClick={() => setMapOpen(true)}><MapPin size={15} />{t("workspace.selectLocationMap")}</button>
          {values.latitude != null && values.longitude != null && <p className="workspace-selected-coordinate">{values.latitude.toFixed(5)}, {values.longitude.toFixed(5)}</p>}
        </div>

        <button className="auth-submit-button" type="submit" disabled={loading || !submissionKey || !values.title.trim() || !values.description.trim() || !values.category || !values.location.trim() || !values.contactNumber.trim()}>
          {t(loading ? "workspace.submittingReport" : "workspace.submitReport")}
        </button>
      </form>
      {mapOpen && <MapLocationPicker session={session} location={values.location} latitude={values.latitude} longitude={values.longitude} onConfirm={(selection) => {
        setMapOpen(false);
        if (selection) {
          setAddressNotice(selection.fallback ? "locationApproximate" : "");
          setValues((current) => ({
            ...current,
            ...selection,
            administrativeAddress: addressFrom(selection.administrativeAddress),
          }));
        }
      }} />}
    </section>
  );
}

export default CitizenEmergencyForm;
