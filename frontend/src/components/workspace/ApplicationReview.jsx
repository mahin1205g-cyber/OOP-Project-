import { useCallback, useEffect, useState } from "react";
import { AlertCircle, CheckCircle2, Users } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import { workspaceErrorText } from "./workspaceErrorText.js";

function ApplicationReview({ session }) {
  const { t, language } = usePreferences();
  const [applications, setApplications] = useState([]);
  const [reasons, setReasons] = useState({});
  const [loading, setLoading] = useState(true);
  const [failed, setFailed] = useState(false);
  const [busyId, setBusyId] = useState(null);
  const [notice, setNotice] = useState(null);
  const path = "/api/admin/applications/rescue-teams";
  const title = t("workspace.applications.teamTitle");

  const load = useCallback(async () => {
    setLoading(true);
    setFailed(false);
    try {
      setApplications(await sermsApi.get(path, session.accessToken));
    } catch {
      setFailed(true);
    } finally {
      setLoading(false);
    }
  }, [path, session.accessToken]);

  useEffect(() => { load(); }, [load]);

  async function decide(application, decision) {
    setBusyId(application.id);
    setNotice(null);
    try {
      await sermsApi.post(`${path}/${application.id}/${decision}`,
        decision === "reject" ? { reason: reasons[application.id] || "" } : {}, session.accessToken);
      setNotice({ success: true, text: t(`workspace.applications.${decision}Success`) });
      await load();
    } catch (error) {
      setNotice({ success: false, text: workspaceErrorText(error, t, "applications.actionFailed") });
    } finally {
      setBusyId(null);
    }
  }

  const dateFormatter = new Intl.DateTimeFormat(language === "bn" ? "bn-BD" : "en", { dateStyle: "medium", timeStyle: "short" });
  return <section className="workspace-panel animate-rise-in application-review-panel">
    <header className="workspace-panel-heading">
      <span className="auth-eyebrow"><Users size={14} />{t("workspace.applications.pendingReview")}</span>
      <h1>{title}</h1>
      <p>{t("workspace.applications.teamDescription")}</p>
    </header>
    {notice && <p className={`auth-alert ${notice.success ? "is-success" : "is-error"}`} role={notice.success ? "status" : "alert"}>{notice.success ? <CheckCircle2 size={16} /> : <AlertCircle size={16} />}{notice.text}</p>}
    {loading && <p className="dashboard-inline-state" role="status">{t("workspace.loading")}</p>}
    {failed && <div className="dashboard-inline-error" role="alert"><AlertCircle size={17} />{t("workspace.loadError")}<button type="button" onClick={load}>{t("workspace.retry")}</button></div>}
    {!loading && !failed && applications.length === 0 && <p className="dashboard-empty-state">{t("workspace.applications.noPending")}</p>}
    {!loading && !failed && applications.length > 0 && <ul className="application-review-list">{applications.map((application) => <li className="application-review-card" key={application.id}>
      <header><div><span className="workspace-report-id">#{application.id} · {dateFormatter.format(new Date(application.submittedAt))}</span><h2>{application.fullName}</h2></div><span className="application-status-badge">{t(`workspace.applicationStatus.${application.status}`)}</span></header>
      <div className="application-review-details">
        <span>@{application.username}</span><span>{application.email}</span><span>{application.mobileNumber}</span>
        {application.proposedTeamName && <><strong>{application.proposedTeamName} · {application.district}</strong><p>{application.teamDescription}</p><p>{t("workspace.applications.proposedLeader")}: {application.leaderInformation}</p></>}
        <p>{application.reason}</p>
      </div>
      <div className="application-review-actions">
        <button type="button" className="workspace-primary-action" disabled={busyId === application.id} onClick={() => decide(application, "approve")}>{t("workspace.applications.approve")}</button>
        <input value={reasons[application.id] || ""} onChange={(event) => setReasons((current) => ({ ...current, [application.id]: event.target.value }))} placeholder={t("workspace.applications.rejectionReason")} aria-label={t("workspace.applications.rejectionReason")} maxLength={1000} />
        <button type="button" className="workspace-danger-action" disabled={busyId === application.id || (reasons[application.id] || "").trim().length < 5} onClick={() => decide(application, "reject")}>{t("workspace.applications.reject")}</button>
      </div>
    </li>)}</ul>}
  </section>;
}

export default ApplicationReview;
