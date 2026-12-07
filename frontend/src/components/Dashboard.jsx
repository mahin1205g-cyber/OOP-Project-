import { useEffect, useMemo, useState } from "react";
import { AlertCircle } from "lucide-react";
import DashboardCards from "./DashboardCards.jsx";
import RecentEmergency from "./RecentEmergency.jsx";
import { sermsApi } from "../api/sermsApi.js";
import { usePreferences } from "../contexts/PreferencesContext.jsx";

function Dashboard({ session }) {
  const { t } = usePreferences();
  const [emergencies, setEmergencies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState(false);
  const endpoint = session.user.role === "ADMIN"
    ? "/api/admin/emergencies"
    : session.user.role === "RESCUE_TEAM"
      ? "/api/rescue-team/emergencies"
      : "/api/citizen/emergencies";

  async function loadEmergencies() {
    setLoading(true);
    setLoadError(false);
    try {
      const results = await sermsApi.get(endpoint, session.accessToken);
      setEmergencies(session.user.role === "ADMIN" ? results.map((row) => row.emergency) : results);
    } catch {
      setLoadError(true);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { loadEmergencies(); }, [endpoint, session.accessToken]);

  const activeCount = useMemo(() => emergencies.filter((item) => !["RESOLVED", "REJECTED"].includes(item.status)).length, [emergencies]);
  const resolvedCount = useMemo(() => emergencies.filter((item) => item.status === "RESOLVED").length, [emergencies]);

  return (
    <div className="dashboard-content animate-rise-in">
      <header className="dashboard-page-heading">
        <h1>{t("dashboard.title")}</h1>
        <p>{t("dashboard.subtitle")}</p>
      </header>
      {loading && <p className="dashboard-inline-state" role="status">{t("workspace.loading")}</p>}
      {loadError && <div className="dashboard-inline-error" role="alert"><AlertCircle size={17} /><span>{t("workspace.loadError")}</span><button type="button" onClick={loadEmergencies}>{t("workspace.retry")}</button></div>}
      {!loading && !loadError && <>
        <DashboardCards activeCount={activeCount} resolvedCount={resolvedCount} />
        {emergencies.length ? <RecentEmergency emergencies={emergencies.slice(0, 5)} /> : <p className="dashboard-empty-state">{t("workspace.noReports")}</p>}
      </>}
    </div>
  );
}

export default Dashboard;
