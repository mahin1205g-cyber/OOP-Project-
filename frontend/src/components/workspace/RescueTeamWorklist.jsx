import { useCallback, useEffect, useState } from "react";
import { AlertCircle, CheckCircle2, MapPin } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import EmergencyMap from "./EmergencyMap.jsx";
import { workspaceErrorText } from "./workspaceErrorText.js";

function RescueTeamWorklist({ session }) {
  const { t, language } = usePreferences();
  const [emergencies, setEmergencies] = useState([]);
  const [notes, setNotes] = useState({});
  const [loading, setLoading] = useState(true);
  const [failed, setFailed] = useState(false);
  const [notice, setNotice] = useState(null);
  const [busyId, setBusyId] = useState(null);

  const load = useCallback(async () => {
    setLoading(true);
    setFailed(false);
    try {
      setEmergencies(await sermsApi.get("/api/rescue-team/emergencies", session.accessToken));
    } catch {
      setFailed(true);
    } finally {
      setLoading(false);
    }
  }, [session.accessToken]);

  useEffect(() => { load(); }, [load]);

  async function accept(emergency) {
    setBusyId(emergency.id);
    setNotice(null);
    try {
      await sermsApi.post(`/api/rescue-team/emergencies/${emergency.id}/accept`, {}, session.accessToken);
      setNotice({ success: true, text: t("workspace.assignmentAccepted") });
      await load();
    } catch (error) {
      setNotice({ success: false, text: workspaceErrorText(error, t) });
    } finally {
      setBusyId(null);
    }
  }

  async function updateProgress(emergency, status) {
    const note = (notes[emergency.id] || "").trim();
    if (!note) {
      setNotice({ success: false, text: t("workspace.progressNoteRequired") });
      return;
    }
    setBusyId(emergency.id);
    setNotice(null);
    try {
      await sermsApi.patch(`/api/rescue-team/emergencies/${emergency.id}/progress`, { status, note }, session.accessToken);
      setNotes((current) => ({ ...current, [emergency.id]: "" }));
      setNotice({ success: true, text: t("workspace.progressSaved") });
      await load();
    } catch (error) {
      setNotice({ success: false, text: workspaceErrorText(error, t) });
    } finally {
      setBusyId(null);
    }
  }

  return (
    <section className="workspace-panel animate-rise-in">
      <header className="workspace-panel-heading"><span className="auth-eyebrow">SERMS</span><h1>{t("workspace.teamTasks")}</h1></header>
      {notice && <p className={`auth-alert ${notice.success ? "is-success" : "is-error"}`} role={notice.success ? "status" : "alert"}>{notice.success ? <CheckCircle2 size={16} /> : <AlertCircle size={16} />}{notice.text}</p>}
      {loading && <p className="dashboard-inline-state" role="status">{t("workspace.loading")}</p>}
      {failed && <div className="dashboard-inline-error" role="alert"><AlertCircle size={17} />{t("workspace.loadError")}<button type="button" onClick={load}>{t("workspace.retry")}</button></div>}
      {!loading && !failed && emergencies.length === 0 && <p className="dashboard-empty-state">{t("workspace.noReports")}</p>}
      {!loading && !failed && <ul className="workspace-report-list">{emergencies.map((emergency) => (
        <li className="workspace-report-card" key={emergency.id}>
          <div className="workspace-report-card-heading"><div><span className="workspace-report-id">#{emergency.id} · {new Intl.DateTimeFormat(language === "bn" ? "bn-BD" : "en", { dateStyle: "medium", timeStyle: "short" }).format(new Date(emergency.submittedAt))}</span><h2>{emergency.title}</h2><p><MapPin size={13} />{emergency.location} · {t(`workspace.categories.${emergency.category}`)}</p></div><span className={`dashboard-status-badge is-${emergency.status.toLowerCase()}`}>{t(`workspace.statuses.${emergency.status}`)}</span></div>
          <p className="workspace-report-description">{emergency.description}</p>
          <p className="workspace-assigned-team">{t("workspace.contactNumber")}: <a href={`tel:${emergency.contactNumber}`}>{emergency.contactNumber}</a></p>
          <p className="workspace-assigned-team">{t("workspace.priority")}: {t(`workspace.priorities.${emergency.priority}`)}</p>
          <EmergencyMap latitude={emergency.latitude} longitude={emergency.longitude} title={emergency.title} />
          {emergency.status !== "RESOLVED" && <div className="workspace-progress-form">
            <label htmlFor={`progress-${emergency.id}`}>{t(emergency.status === "IN_PROGRESS" ? "workspace.finalRescueReport" : "workspace.progressNote")}</label>
            <textarea id={`progress-${emergency.id}`} value={notes[emergency.id] || ""} onChange={(event) => setNotes((current) => ({ ...current, [emergency.id]: event.target.value }))} maxLength={1000} rows={3} />
            <div className="workspace-action-row">
              {emergency.status === "ASSIGNED" && <button type="button" className="workspace-secondary-action" disabled={busyId === emergency.id} onClick={() => accept(emergency)}>{t("workspace.acceptAssignment")}</button>}
              {emergency.status === "ACCEPTED" && <button type="button" className="workspace-primary-action" disabled={busyId === emergency.id || !(notes[emergency.id] || "").trim()} onClick={() => updateProgress(emergency, "IN_PROGRESS")}>{t("workspace.markInProgress")}</button>}
              {emergency.status === "IN_PROGRESS" && <button type="button" className="workspace-primary-action" disabled={busyId === emergency.id || !(notes[emergency.id] || "").trim()} onClick={() => updateProgress(emergency, "RESOLVED")}>{t("workspace.submitFinalReport")}</button>}
            </div>
          </div>}
        </li>
      ))}</ul>}
    </section>
  );
}

export default RescueTeamWorklist;
