import { useCallback, useEffect, useState } from "react";
import { AlertCircle, CheckCircle2, UserPlus, Users } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import { workspaceErrorText } from "./workspaceErrorText.js";

function TeamMemberManagement({ session }) {
  const { t } = usePreferences();
  const [team, setTeam] = useState(null);
  const [eligibleMembers, setEligibleMembers] = useState([]);
  const [selectedUserId, setSelectedUserId] = useState("");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [busyMemberId, setBusyMemberId] = useState(null);
  const [error, setError] = useState(null);
  const [notice, setNotice] = useState(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [teamView, candidates] = await Promise.all([
        sermsApi.get("/api/rescue-team/team", session.accessToken),
        sermsApi.get("/api/rescue-team/team/eligible-members", session.accessToken),
      ]);
      setTeam(teamView);
      setEligibleMembers(candidates);
      setSelectedUserId((current) => candidates.some((member) => String(member.userId) === current)
        ? current : String(candidates[0]?.userId || ""));
    } catch (requestError) {
      setError(requestError);
    } finally {
      setLoading(false);
    }
  }, [session.accessToken]);

  useEffect(() => { load(); }, [load]);

  async function addMember(event) {
    event.preventDefault();
    if (!selectedUserId) return;
    setSubmitting(true);
    setError(null);
    setNotice(null);
    try {
      await sermsApi.post("/api/rescue-team/team/members", { userId: Number(selectedUserId) }, session.accessToken);
      setNotice({ success: true, text: t("workspace.applications.memberAdded") });
      await load();
    } catch (requestError) {
      setError(requestError);
    } finally {
      setSubmitting(false);
    }
  }

  async function removeMember(member) {
    setBusyMemberId(member.id);
    setError(null);
    setNotice(null);
    try {
      await sermsApi.delete(`/api/rescue-team/team/members/${member.id}`, session.accessToken);
      setNotice({ success: true, text: t("workspace.applications.memberRemoved") });
      await load();
    } catch (requestError) {
      setError(requestError);
    } finally {
      setBusyMemberId(null);
    }
  }

  const selectedMember = eligibleMembers.find((member) => String(member.userId) === selectedUserId);
  const atCapacity = team && team.activeMemberCount >= team.memberLimit;
  const inactiveTeam = team?.teamStatus === "INACTIVE";

  return <section className="workspace-panel animate-rise-in application-review-panel">
    <header className="workspace-panel-heading">
      <span className="auth-eyebrow"><Users size={14} />{t("nav.memberManagement")}</span>
      <h1>{t("workspace.memberManagementTitle")}</h1>
      <p>{t("workspace.memberManagementDescription")}</p>
    </header>
    {notice && <p className={`auth-alert ${notice.success ? "is-success" : "is-error"}`} role={notice.success ? "status" : "alert"}>
      {notice.success ? <CheckCircle2 size={16} /> : <AlertCircle size={16} />}{notice.text}
    </p>}
    {loading && <p className="dashboard-inline-state" role="status">{t("workspace.loading")}</p>}
    {error && <div className="dashboard-inline-error" role="alert"><AlertCircle size={17} />{workspaceErrorText(error, t, "workspace.loadError")}<button type="button" onClick={load}>{t("workspace.retry")}</button></div>}
    {!loading && !error && team && <>
      <article className="team-management-card team-leader-overview">
        <header className="team-management-card-heading"><div><span className="workspace-report-id">#{team.id} · {team.district}</span><h2>{team.name}</h2></div>
          <span className={`team-state-badge${team.active ? " is-active" : ""}`}>{t(`workspace.teamStatus.${team.teamStatus}`)}</span>
        </header>
        <div className="team-management-meta"><span>{t("workspace.teamMemberCount")}: {team.activeMemberCount}/{team.memberLimit}</span>
          <span>{t("workspace.teamAvailabilityLabel")}: {t(`workspace.teamAvailability.${team.availabilityStatus}`)}</span>
          <span>{t("workspace.teamCapacityRule")}</span></div>
      </article>
      <form className="team-member-form" onSubmit={addMember}>
        <h3><UserPlus size={15} />{t("workspace.addExistingMemberTitle")}</h3>
        {inactiveTeam && <p className="auth-field-hint">{t("workspace.applications.teamInactiveHint")}</p>}
        {atCapacity && <p className="auth-field-hint">{t("workspace.memberCapacityReached")}</p>}
        {!eligibleMembers.length && !inactiveTeam && !atCapacity && <p className="dashboard-empty-state">{t("workspace.noEligibleMembers")}</p>}
        <div className="team-member-fields">
          <label className="auth-field" htmlFor="eligibleRescueMember">
            <span>{t("workspace.selectEligibleMember")}</span>
            <select id="eligibleRescueMember" value={selectedUserId} onChange={(event) => setSelectedUserId(event.target.value)} required disabled={!eligibleMembers.length || inactiveTeam || atCapacity}>
              {!eligibleMembers.length && <option value="">{t("workspace.noEligibleMembers")}</option>}
              {eligibleMembers.map((member) => <option key={member.userId} value={member.userId}>#{member.userId} · {member.fullName} (@{member.username})</option>)}
            </select>
          </label>
          <button className="workspace-primary-action" type="submit" disabled={submitting || !selectedUserId || inactiveTeam || atCapacity}>
            {t(submitting ? "workspace.addingMember" : "workspace.addExistingMember")}
          </button>
        </div>
        {selectedMember && <p className="workspace-selected-team"><strong>{selectedMember.email}</strong><span>{selectedMember.mobileNumber}</span></p>}
      </form>
      <h2 className="application-section-title"><Users size={15} />{t("workspace.applications.memberList")}</h2>
      {team.members.length === 0 && <p className="dashboard-empty-state">{t("workspace.teamNoMembers")}</p>}
      <ul className="team-member-list">{team.members.map((member) => <li key={member.id}>
        <span><strong>{member.fullName}</strong><small>#{member.userId} · @{member.username} · {member.email} · {member.mobileNumber}</small></span>
        <span className="team-member-controls">
          {member.teamLeader && <span className="team-leader-tag">{t("workspace.teamLeader")}</span>}
          {member.active && !member.teamLeader && <button type="button" className="workspace-danger-action"
            disabled={busyMemberId === member.id || (team.active && team.activeMemberCount <= 5)} onClick={() => removeMember(member)}>
            {t("workspace.applications.removeMember")}
          </button>}
        </span>
      </li>)}</ul>
      {team.active && team.activeMemberCount <= 5 && <p className="auth-field-hint">{t("workspace.minimumMembersRemovalHint")}</p>}
    </>}
  </section>;
}

export default TeamMemberManagement;
