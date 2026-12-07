import { useCallback, useEffect, useState } from "react";
import { AlertCircle, CheckCircle2, ShieldCheck, Users } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import { workspaceErrorText } from "./workspaceErrorText.js";

function TeamLeaderWorkspace({ session }) {
  const { t, language } = usePreferences();
  const [team, setTeam] = useState(null);
  const [applications, setApplications] = useState([]);
  const [membershipHistory, setMembershipHistory] = useState([]);
  const [reasons, setReasons] = useState({});
  const [loading, setLoading] = useState(true);
  const [failed, setFailed] = useState(false);
  const [busyId, setBusyId] = useState(null);
  const [notice, setNotice] = useState(null);

  const load = useCallback(async () => {
    setLoading(true);
    setFailed(false);
    try {
      const [teamView, pending, history] = await Promise.all([
        sermsApi.get("/api/rescue-team/team", session.accessToken),
        sermsApi.get("/api/rescue-team/team/join-applications", session.accessToken),
        sermsApi.get("/api/rescue-team/team/membership-history", session.accessToken),
      ]);
      setTeam(teamView);
      setApplications(pending);
      setMembershipHistory(history);
    } catch { setFailed(true); }
    finally { setLoading(false); }
  }, [session.accessToken]);
  useEffect(() => { load(); }, [load]);

  async function decide(application, action) {
    setBusyId(application.id);
    setNotice(null);
    try {
      await sermsApi.post(`/api/rescue-team/team/join-applications/${application.id}/${action}`,
        action === "reject" ? { reason: reasons[application.id] || "" } : {}, session.accessToken);
      setNotice({ success: true, text: t(`workspace.applications.${action}Success`) });
      await load();
    } catch (error) {
      setNotice({ success: false, text: workspaceErrorText(error, t, "workspace.applications.actionFailed") });
    } finally { setBusyId(null); }
  }

  async function removeMember(member) {
    setBusyId(member.id);
    setNotice(null);
    try {
      await sermsApi.delete(`/api/rescue-team/team/members/${member.id}`, session.accessToken);
      setNotice({ success: true, text: t("workspace.applications.memberRemoved") });
      await load();
    } catch (error) {
      setNotice({ success: false, text: workspaceErrorText(error, t, "workspace.applications.actionFailed") });
    } finally { setBusyId(null); }
  }

  const dateFormatter = new Intl.DateTimeFormat(language === "bn" ? "bn-BD" : "en", { dateStyle: "medium", timeStyle: "short" });
  return <section className="workspace-panel animate-rise-in application-review-panel">
    <header className="workspace-panel-heading"><span className="auth-eyebrow"><ShieldCheck size={14} />{t("workspace.applications.teamLeader")}</span><h1>{t("workspace.applications.leaderTitle")}</h1><p>{t("workspace.applications.leaderDescription")}</p></header>
    {notice && <p className={`auth-alert ${notice.success ? "is-success" : "is-error"}`} role={notice.success ? "status" : "alert"}>{notice.success ? <CheckCircle2 size={16} /> : <AlertCircle size={16} />}{notice.text}</p>}
    {loading && <p className="dashboard-inline-state" role="status">{t("workspace.loading")}</p>}
    {failed && <div className="dashboard-inline-error" role="alert"><AlertCircle size={17} />{t("workspace.loadError")}<button type="button" onClick={load}>{t("workspace.retry")}</button></div>}
    {!loading && !failed && team && <>
      <article className="team-management-card team-leader-overview">
        <header className="team-management-card-heading"><div><span className="workspace-report-id">#{team.id} · {team.district}</span><h2>{team.name}</h2></div><span className={`team-state-badge${team.active ? " is-active" : ""}`}>{t(`workspace.teamStatus.${team.teamStatus}`)}</span></header>
        <div className="team-management-meta"><span>{t("workspace.teamMemberCount")}: {team.activeMemberCount}/{team.memberLimit}</span><span>{t("workspace.teamWorkload")}: {team.activeAssignmentCount}</span><span>{t("workspace.teamAvailabilityLabel")}: {t(`workspace.teamAvailability.${team.availabilityStatus}`)}</span></div>
        <h2 className="application-section-title"><Users size={15} />{t("workspace.applications.memberList")}</h2>
        {team.members.length === 0 && <p className="dashboard-empty-state">{t("workspace.teamNoMembers")}</p>}
        <ul className="team-member-list">{team.members.map((member) => <li key={member.id}><span><strong>{member.fullName}</strong><small>@{member.username} · {member.email} · {member.mobileNumber}</small></span><span className="team-member-controls">{member.teamLeader && <span className="team-leader-tag">{t("workspace.teamLeader")}</span>}{member.active && !member.teamLeader && <button type="button" className="workspace-danger-action" disabled={busyId === member.id} onClick={() => removeMember(member)}>{t("workspace.applications.removeMember")}</button>}</span></li>)}</ul>
      </article>
      <section className="team-membership-history"><h2 className="application-section-title">{t("workspace.applications.membershipHistory")}</h2>
        {membershipHistory.length === 0 ? <p className="dashboard-empty-state">{t("workspace.applications.noMembershipHistory")}</p> : <ol>{membershipHistory.map((event) => <li key={event.id}><strong>{t(`workspace.applications.membershipActions.${event.action}`)} · {event.memberName}</strong><span>{event.performedBy} · {dateFormatter.format(new Date(event.performedAt))}</span></li>)}</ol>}
      </section>
      <h2 className="application-section-title"><Users size={15} />{t("workspace.applications.pendingJoinTitle")} <span className="application-count">{applications.length}</span></h2>
      {applications.length === 0 && <p className="dashboard-empty-state">{t("workspace.applications.noPending")}</p>}
      <ul className="application-review-list">{applications.map((application) => <li className="application-review-card" key={application.id}>
        <header><div><span className="workspace-report-id">#{application.id} · {dateFormatter.format(new Date(application.submittedAt))}</span><h2>{application.fullName}</h2></div><span className="application-status-badge">{t(`workspace.applicationStatus.${application.status}`)}</span></header>
        <div className="application-review-details"><span>@{application.username}</span><span>{application.email}</span><span>{application.mobileNumber}</span><p>{application.reason}</p></div>
        <div className="application-review-actions"><button type="button" className="workspace-primary-action" disabled={busyId === application.id || team.activeMemberCount >= team.memberLimit} onClick={() => decide(application, "approve")}>{t("workspace.applications.approve")}</button><input value={reasons[application.id] || ""} onChange={(event) => setReasons((current) => ({ ...current, [application.id]: event.target.value }))} placeholder={t("workspace.applications.rejectionReason")} aria-label={t("workspace.applications.rejectionReason")} maxLength={1000} /><button type="button" className="workspace-danger-action" disabled={busyId === application.id || (reasons[application.id] || "").trim().length < 5} onClick={() => decide(application, "reject")}>{t("workspace.applications.reject")}</button></div>
      </li>)}</ul>
    </>}
  </section>;
}

export default TeamLeaderWorkspace;
