import { useCallback, useEffect, useState } from "react";
import { AlertCircle, Clock3, MapPin } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import EmergencyMap from "./EmergencyMap.jsx";

function formatTime(value, language) {
  return new Intl.DateTimeFormat(language === "bn" ? "bn-BD" : "en", { dateStyle: "medium", timeStyle: "short" }).format(new Date(value));
}

function MyReports({ session, refreshKey = 0 }) {
  const { t, language } = usePreferences();
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const [failed, setFailed] = useState(false);

  const loadReports = useCallback(async () => {
    setLoading(true);
    setFailed(false);
    try {
      setReports(await sermsApi.get("/api/citizen/emergencies", session.accessToken));
    } catch {
      setFailed(true);
    } finally {
      setLoading(false);
    }
  }, [session.accessToken]);

  useEffect(() => { loadReports(); }, [loadReports, refreshKey]);

  return (
    <section className="workspace-panel animate-rise-in">
      <header className="workspace-panel-heading"><span className="auth-eyebrow">SERMS</span><h1>{t("nav.myReports")}</h1></header>
      {loading && <p className="dashboard-inline-state" role="status">{t("workspace.loading")}</p>}
      {failed && <div className="dashboard-inline-error" role="alert"><AlertCircle size={17} />{t("workspace.loadError")}<button type="button" onClick={loadReports}>{t("workspace.retry")}</button></div>}
      {!loading && !failed && reports.length === 0 && <p className="dashboard-empty-state">{t("workspace.noReports")}</p>}
      {!loading && !failed && <ul className="workspace-report-list">{reports.map((report) => <ReportCard key={report.id} report={report} session={session} t={t} language={language} />)}</ul>}
    </section>
  );
}

function ReportCard({ report, session, t, language }) {
  const [tracking, setTracking] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(false);
  const displayReport = tracking?.emergency || report;

  async function toggleTracking() {
    if (tracking) { setTracking(null); return; }
    setLoading(true);
    setError(false);
    try {
      setTracking(await sermsApi.get(`/api/citizen/emergencies/${report.id}/tracking`, session.accessToken));
    } catch {
      setError(true);
    } finally {
      setLoading(false);
    }
  }

  return (
    <li className="workspace-report-card">
      <div className="workspace-report-card-heading"><div><span className="workspace-report-id">#{displayReport.id} · {formatTime(displayReport.submittedAt, language)}</span><h2>{displayReport.title}</h2><p><MapPin size={13} />{displayReport.location} · {t(`workspace.categories.${displayReport.category}`)}</p></div><span className={`dashboard-status-badge is-${displayReport.status.toLowerCase()}`}>{t(`workspace.statuses.${displayReport.status}`)}</span></div>
      <p className="workspace-report-description">{displayReport.description}</p>
      <p className="workspace-assigned-team">{t("workspace.contactNumber")}: {displayReport.contactNumber}</p>
      <p className="workspace-assigned-team">{t("workspace.priority")}: {t(`workspace.priorities.${displayReport.priority}`)}</p>
      <p className="workspace-assigned-team">{t("workspace.assignedTeam")}: {displayReport.assignedTeamName || t("workspace.noneAssigned")}</p>
      {displayReport.rejectionReason && <p className="workspace-rejection-note"><strong>{t("workspace.rejectionReason")}:</strong> {displayReport.rejectionReason}</p>}
      <button type="button" className="workspace-history-toggle" onClick={toggleTracking}><Clock3 size={14} />{t(tracking ? "workspace.hideTimeline" : "workspace.viewTimeline")}</button>
      {loading && <p className="dashboard-inline-state" role="status">{t("workspace.loading")}</p>}
      {error && <p className="auth-alert is-error" role="alert">{t("workspace.timelineUnavailable")}</p>}
      {tracking && <div className="workspace-citizen-tracking"><EmergencyMap latitude={displayReport.latitude} longitude={displayReport.longitude} title={displayReport.title} />
        <h3>{t("workspace.statusTimeline")}</h3>
        {tracking.statusHistory.length === 0 ? <p className="dashboard-empty-state">{t("workspace.timelineEmpty")}</p> : <ol className="workspace-timeline">{tracking.statusHistory.map((item) => <li key={item.id}><strong>{t(`workspace.statuses.${item.status}`)}</strong><span>{formatTime(item.changedAt, language)}</span>{item.note && <p>{item.note}</p>}</li>)}</ol>}
        {tracking.progressUpdates.length > 0 && <><h3>{t("workspace.progressHistory")}</h3><ol className="workspace-timeline">{tracking.progressUpdates.map((item) => <li key={item.id}><strong>{t(`workspace.statuses.${item.status}`)}</strong><span>{item.updatedBy} · {formatTime(item.updatedAt, language)}</span><p>{item.note}</p></li>)}</ol></>}
      </div>}
    </li>
  );
}

export default MyReports;
