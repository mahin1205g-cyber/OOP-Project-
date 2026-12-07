import { useCallback, useEffect, useState } from "react";
import { AlertCircle, ArrowRight, CheckCircle2, Users } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import { workspaceErrorText } from "./workspaceErrorText.js";

function AdminTeamList({ session, onManageTeams }) {
  const { t, language } = usePreferences();
  const [teams, setTeams] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [notice, setNotice] = useState(null);
  const [busyTeamId, setBusyTeamId] = useState(null);

  const loadTeams = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setTeams(await sermsApi.get("/api/admin/rescue-teams", session.accessToken));
    } catch (requestError) {
      setError(requestError);
    } finally {
      setLoading(false);
    }
  }, [session.accessToken]);

  useEffect(() => { loadTeams(); }, [loadTeams]);

  async function makeTeamAvailable(team) {
    setBusyTeamId(team.id);
    setNotice(null);
    try {
      if (team.active) {
        await sermsApi.patch(`/api/admin/rescue-teams/${team.id}/availability`, { status: "AVAILABLE" }, session.accessToken);
      } else {
        await sermsApi.patch(`/api/admin/rescue-teams/${team.id}/activation`, { active: true, leaderMemberId: team.leaderMemberId }, session.accessToken);
      }
      setNotice({ success: true, text: t("workspace.teamManagementSaved") });
      await loadTeams();
    } catch (requestError) {
      setNotice({ success: false, text: workspaceErrorText(requestError, t, "workspace.teamManagementFailed") });
    } finally {
      setBusyTeamId(null);
    }
  }

  const dateFormatter = new Intl.DateTimeFormat(language === "bn" ? "bn-BD" : "en", { dateStyle: "medium", timeStyle: "short" });

  return <section className="workspace-panel animate-rise-in application-review-panel">
    <header className="workspace-panel-heading">
      <span className="auth-eyebrow"><Users size={14} />{t("nav.teamList")}</span>
      <h1>{t("workspace.teamListTitle")}</h1>
      <p>{t("workspace.teamListDescription")}</p>
    </header>
    <div className="team-list-toolbar">
      <span>{t("workspace.teamCount")}: {teams.length}</span>
      <button className="workspace-primary-action" type="button" onClick={onManageTeams}>
        {t("workspace.manageTeams")} <ArrowRight size={15} />
      </button>
    </div>
    {notice && <p className={`auth-alert ${notice.success ? "is-success" : "is-error"}`} role={notice.success ? "status" : "alert"}>{notice.text}</p>}
    {loading && <p className="dashboard-inline-state" role="status">{t("workspace.loading")}</p>}
    {error && <div className="dashboard-inline-error" role="alert"><AlertCircle size={17} />{workspaceErrorText(error, t, "workspace.loadError")}<button type="button" onClick={loadTeams}>{t("workspace.retry")}</button></div>}
    {!loading && !error && teams.length === 0 && <p className="dashboard-empty-state">{t("workspace.noTeamsYet")}</p>}
    {!loading && !error && teams.length > 0 && <ul className="team-management-list">
      {teams.map((team) => {
        const leader = team.members.find((member) => member.teamLeader);
        const canPrepare = team.active
          ? team.availabilityStatus !== "AVAILABLE" && team.activeAssignmentCount === 0
          : team.activeMemberCount >= 5 && team.leaderMemberId && team.activeAssignmentCount === 0 && leader?.active;
        return <li className="team-management-card" key={team.id}>
          <header className="team-management-card-heading">
            <div><span className="workspace-report-id">#{team.id} · {team.district}</span><h2>{team.name}</h2></div>
            <span className={`team-state-badge${team.active ? " is-active" : ""}`}>{t(`workspace.teamStatus.${team.teamStatus}`)}</span>
          </header>
          {team.description && <p className="team-list-description">{team.description}</p>}
          <div className="team-management-meta">
            <span>{t("workspace.teamLeader")}: {leader?.fullName || t("workspace.teamListNoLeader")}</span>
            <span>{t("workspace.teamMemberCount")}: {team.activeMemberCount}/{team.memberLimit}</span>
            <span>{t("workspace.teamAvailabilityLabel")}: {t(`workspace.teamAvailability.${team.availabilityStatus}`)}</span>
            <span>{t("workspace.teamWorkload")}: {team.activeAssignmentCount}</span>
            <span className={team.eligible ? "team-list-eligible" : "team-list-ineligible"}>
              {team.eligible ? <CheckCircle2 size={13} /> : <AlertCircle size={13} />}
              {t(team.eligible ? "workspace.teamListEligible" : "workspace.teamListIneligible")}
            </span>
          </div>
          {canPrepare && <button type="button" className="workspace-primary-action team-list-manage" disabled={busyTeamId === team.id} onClick={() => makeTeamAvailable(team)}>{t(team.active ? "workspace.setTeamAvailable" : "workspace.activateTeam")}</button>}
          <details className="team-list-details">
            <summary>{t("workspace.teamListDetails")}</summary>
            <h3>{t("workspace.applications.memberList")}</h3>
            {team.members.length === 0 && <p className="dashboard-empty-state">{t("workspace.teamNoMembers")}</p>}
            {team.members.length > 0 && <ul className="team-member-list">{team.members.map((member) => <li key={member.id}>
              <span><strong>{member.fullName}</strong><small>#{member.userId} · @{member.username} · {member.email} · {member.mobileNumber}</small></span>
              <span className="team-member-controls">
                {!member.active && <span className="team-state-badge">{t("workspace.memberInactive")}</span>}
                {member.teamLeader && <span className="team-leader-tag">{t("workspace.teamLeader")}</span>}
              </span>
            </li>)}</ul>}
            <h3>{t("workspace.currentAssignments")}</h3>
            {team.activeAssignments.length === 0 && <p className="dashboard-empty-state">{t("workspace.noActiveAssignments")}</p>}
            {team.activeAssignments.length > 0 && <ul className="team-current-assignments">{team.activeAssignments.map((assignment) => <li key={assignment.id}>
              <strong>#{assignment.id} · {assignment.title}</strong>
              <span>{t(`workspace.statuses.${assignment.status}`)} · {t(`workspace.priorities.${assignment.priority}`)}</span>
              <small>{dateFormatter.format(new Date(assignment.submittedAt))}</small>
            </li>)}</ul>}
          </details>
          <button type="button" className="workspace-secondary-action team-list-manage" onClick={onManageTeams}>
            {t("workspace.manageTeamDetails")}
          </button>
        </li>;
      })}
    </ul>}
  </section>;
}

export default AdminTeamList;
