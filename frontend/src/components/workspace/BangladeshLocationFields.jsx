import { useEffect, useState } from "react";
import { AlertCircle, MapPin } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";

const EMPTY_CHOICES = { divisions: [], districts: [], upazilas: [], unions: [], wards: [] };
const MANUAL_LOCATION_OPTION = "__serms_manual_location__";

function BangladeshLocationFields({ session, value, onChange }) {
  const { t } = usePreferences();
  const [choices, setChoices] = useState(EMPTY_CHOICES);
  const [loading, setLoading] = useState({});
  const [loadErrors, setLoadErrors] = useState({});
  const [manualFields, setManualFields] = useState({});
  const [retryVersion, setRetryVersion] = useState(0);

  useEffect(() => {
    let active = true;
    setLoading((current) => ({ ...current, divisions: true }));
    setLoadErrors((current) => ({ ...current, divisions: false }));
    sermsApi.get("/api/locations/divisions", session.accessToken)
      .then((divisions) => { if (active) setChoices((current) => ({ ...current, divisions })); })
      .catch(() => { if (active) setLoadErrors((current) => ({ ...current, divisions: true })); })
      .finally(() => { if (active) setLoading((current) => ({ ...current, divisions: false })); });
    return () => { active = false; };
  }, [session.accessToken, retryVersion]);

  useEffect(() => {
    if (!choices.divisions.includes(value.division)) {
      setLoading((current) => ({ ...current, districts: false, upazilas: false, unions: false, wards: false }));
      return undefined;
    }
    let active = true;
    setLoading((current) => ({ ...current, districts: true }));
    setLoadErrors((current) => ({ ...current, districts: false }));
    const params = new URLSearchParams({ division: value.division });
    sermsApi.get(`/api/locations/districts?${params}`, session.accessToken)
      .then((districts) => { if (active) setChoices((current) => ({ ...current, districts })); })
      .catch(() => { if (active) setLoadErrors((current) => ({ ...current, districts: true })); })
      .finally(() => { if (active) setLoading((current) => ({ ...current, districts: false })); });
    return () => { active = false; };
  }, [session.accessToken, value.division, choices.divisions, retryVersion]);

  useEffect(() => {
    if (!choices.divisions.includes(value.division) || !choices.districts.includes(value.district)) {
      setLoading((current) => ({ ...current, upazilas: false, unions: false, wards: false }));
      return undefined;
    }
    let active = true;
    setLoading((current) => ({ ...current, upazilas: true }));
    setLoadErrors((current) => ({ ...current, upazilas: false }));
    const params = new URLSearchParams({ division: value.division, district: value.district });
    sermsApi.get(`/api/locations/upazilas?${params}`, session.accessToken)
      .then((upazilas) => { if (active) setChoices((current) => ({ ...current, upazilas })); })
      .catch(() => { if (active) setLoadErrors((current) => ({ ...current, upazilas: true })); })
      .finally(() => { if (active) setLoading((current) => ({ ...current, upazilas: false })); });
    return () => { active = false; };
  }, [session.accessToken, value.division, value.district, choices.divisions, retryVersion]);

  useEffect(() => {
    if (!choices.divisions.includes(value.division) || !choices.districts.includes(value.district)
        || !choices.upazilas.includes(value.administrativeArea)) {
      setLoading((current) => ({ ...current, unions: false, wards: false }));
      return undefined;
    }
    let active = true;
    setLoading((current) => ({ ...current, unions: true }));
    setLoadErrors((current) => ({ ...current, unions: false }));
    const params = new URLSearchParams({
      division: value.division,
      district: value.district,
      upazila: value.administrativeArea,
    });
    sermsApi.get(`/api/locations/unions?${params}`, session.accessToken)
      .then((unions) => { if (active) setChoices((current) => ({ ...current, unions })); })
      .catch(() => { if (active) setLoadErrors((current) => ({ ...current, unions: true })); })
      .finally(() => { if (active) setLoading((current) => ({ ...current, unions: false })); });
    return () => { active = false; };
  }, [session.accessToken, value.division, value.district, value.administrativeArea, choices.divisions, choices.districts, choices.upazilas, retryVersion]);

  useEffect(() => {
    if (!choices.divisions.includes(value.division) || !choices.districts.includes(value.district)) {
      setLoading((current) => ({ ...current, wards: false }));
      return undefined;
    }
    let active = true;
    setLoading((current) => ({ ...current, wards: true }));
    setLoadErrors((current) => ({ ...current, wards: false }));
    const params = new URLSearchParams({ division: value.division, district: value.district });
    if (choices.upazilas.includes(value.administrativeArea)) params.set("upazila", value.administrativeArea);
    if (choices.unions.includes(value.subAdministrativeArea)) params.set("union", value.subAdministrativeArea);
    sermsApi.get(`/api/locations/wards?${params}`, session.accessToken)
      .then((wards) => { if (active) setChoices((current) => ({ ...current, wards })); })
      .catch(() => { if (active) setLoadErrors((current) => ({ ...current, wards: true })); })
      .finally(() => { if (active) setLoading((current) => ({ ...current, wards: false })); });
    return () => { active = false; };
  }, [session.accessToken, value.division, value.district, value.administrativeArea, value.subAdministrativeArea, choices.divisions, choices.districts, choices.upazilas, choices.unions, retryVersion]);

  function update(field, nextValue, reset = []) {
    onChange({ ...value, [field]: nextValue, ...Object.fromEntries(reset.map((key) => [key, ""])) });
    setLoadErrors({});
    if (reset.length) {
      setManualFields((current) => ({
        ...current,
        ...Object.fromEntries(reset.map((key) => [key, false])),
      }));
    }
    if (field === "division") {
      setChoices((current) => ({ ...current, districts: [], upazilas: [], unions: [], wards: [] }));
    } else if (field === "district") {
      setChoices((current) => ({ ...current, upazilas: [], unions: [], wards: [] }));
    } else if (field === "administrativeArea") {
      setChoices((current) => ({ ...current, unions: [], wards: [] }));
    } else if (field === "subAdministrativeArea") {
      setChoices((current) => ({ ...current, wards: [] }));
    }
  }

  function retryLocations() {
    setLoadErrors({});
    setRetryVersion((current) => current + 1);
  }

  function selectLocation(field, nextValue, reset) {
    const useManualEntry = nextValue === MANUAL_LOCATION_OPTION;
    setManualFields((current) => ({ ...current, [field]: useManualEntry }));
    update(field, useManualEntry ? "" : nextValue, reset);
  }

  function renderSearchField({ id, field, label, list, placeholder, disabled, loadingKey, reset = [] }) {
    const manualMode = manualFields[field]
      ?? (Boolean(value[field]) && !list.includes(value[field]));

    function optionLabel(option) {
      if (field !== "division") return option;
      const translated = t(`workspace.divisionNames.${option}`);
      return translated.startsWith("workspace.divisionNames.") ? option : translated;
    }

    return (
      <div className="auth-field location-select-field">
        <label htmlFor={id}>{label}</label>
        <div className="auth-input-wrap">
          <select
            id={id}
            name={id}
            value={manualMode ? MANUAL_LOCATION_OPTION : value[field] || ""}
            onChange={(event) => selectLocation(field, event.target.value, reset)}
            disabled={disabled}
            aria-describedby={manualMode ? `${id}-manual-hint` : undefined}
          >
            <option value="" disabled>{t(placeholder)}</option>
            {list.map((option) => <option key={option} value={option}>{optionLabel(option)}</option>)}
            <option value={MANUAL_LOCATION_OPTION}>{t("workspace.locationEnterManually")}</option>
          </select>
          {loading[loadingKey] && <span className="location-loading-dot" aria-hidden="true" />}
        </div>
        {manualMode && (
          <div className="auth-input-wrap location-manual-input-wrap">
            <input
              id={`${id}Manual`}
              name={`${id}Manual`}
              value={value[field] || ""}
              onChange={(event) => update(field, event.target.value, reset)}
              autoComplete="off"
              maxLength={255}
              placeholder={t("workspace.locationNamePlaceholder")}
              aria-label={`${label}: ${t("workspace.locationNamePlaceholder")}`}
              aria-describedby={`${id}-manual-hint`}
            />
          </div>
        )}
        {manualMode && <p className="auth-field-hint" id={`${id}-manual-hint`}>{t("workspace.locationManualHint")}</p>}
        {!loading[loadingKey] && !loadErrors[loadingKey] && !disabled && list.length === 0
          && <p className="auth-field-hint">{t("workspace.locationOptionsEmpty")}</p>}
      </div>
    );
  }

  return (
    <section className="workspace-address-fields" aria-labelledby="administrativeAddressHeading">
      <div className="workspace-address-heading">
        <MapPin size={17} aria-hidden="true" />
        <div>
          <h2 id="administrativeAddressHeading">{t("workspace.administrativeLocation")}</h2>
          <p>{t("workspace.locationSourceNote")}</p>
        </div>
      </div>
      {Object.values(loadErrors).some(Boolean) && (
        <p className="auth-alert is-warning" role="status">
          <AlertCircle size={16} />
          <span>{t("workspace.locationOptionsUnavailable")}</span>
          <button className="location-retry-button" type="button" onClick={retryLocations}>{t("workspace.locationRetry")}</button>
        </p>
      )}
      <div className="workspace-address-grid">
        {renderSearchField({ id: "emergencyDivision", field: "division", label: t("workspace.division"), list: choices.divisions, placeholder: "workspace.selectDivision", loadingKey: "divisions", reset: ["district", "administrativeArea", "subAdministrativeArea", "ward", "locality"] })}
        {renderSearchField({ id: "emergencyDistrict", field: "district", label: t("workspace.district"), list: choices.districts, placeholder: "workspace.selectDistrict", loadingKey: "districts", disabled: !value.division, reset: ["administrativeArea", "subAdministrativeArea", "ward", "locality"] })}
        {renderSearchField({ id: "emergencyAdministrativeArea", field: "administrativeArea", label: t("workspace.upazilaMetro"), list: choices.upazilas, placeholder: "workspace.selectUpazila", loadingKey: "upazilas", disabled: !value.district, reset: ["subAdministrativeArea", "ward", "locality"] })}
        {renderSearchField({ id: "emergencySubAdministrativeArea", field: "subAdministrativeArea", label: t("workspace.union"), list: choices.unions, placeholder: "workspace.selectUnion", loadingKey: "unions", disabled: !value.administrativeArea, reset: ["ward", "locality"] })}
        {renderSearchField({ id: "emergencyWard", field: "ward", label: t("workspace.ward"), list: choices.wards, placeholder: "workspace.selectWard", loadingKey: "wards", disabled: !value.district, reset: ["locality"] })}
        <div className="auth-field">
          <label htmlFor="emergencyLocality">{t("workspace.localityRoad")}</label>
          <div className="auth-input-wrap"><input id="emergencyLocality" name="emergencyLocality" value={value.locality || ""} onChange={(event) => update("locality", event.target.value)} maxLength={255} /></div>
        </div>
        <div className="auth-field">
          <label htmlFor="emergencyLandmark">{t("workspace.landmark")}</label>
          <div className="auth-input-wrap"><input id="emergencyLandmark" name="emergencyLandmark" value={value.landmark || ""} onChange={(event) => update("landmark", event.target.value)} maxLength={255} /></div>
        </div>
      </div>
    </section>
  );
}

export default BangladeshLocationFields;
