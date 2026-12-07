import { useCallback, useEffect, useState } from "react";
import { AlertCircle, CheckCircle2, Plus, ShieldCheck, Users } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import AuthTextField from "../auth/AuthTextField.jsx";
import { workspaceErrorText } from "./workspaceErrorText.js";

const emptyMember = { fullName: "", username: "", email: "", mobileNumber: "", password: "" };

function RescueTeamManagement({ session }) {
  const { t, language } = usePreferences();
  const [teams, setTeams] = useState([]);
  const [capacity, setCapacity] = useState(null);
  const [teamDraft, setTeamDraft] = useState({ name: "", district: "" });
  const [leaders, setLeaders] = useState({});
  const [loading, setLoading] = useState(true);
  const [failed, setFailed] = useState(false);
  const [busyTeamId, setBusyTeamId] = useState(null);
  const [creating, setCreating] = useState(false);
  const [notice, setNotice] = useState(null);
  const [openHistoryTeamId, setOpenHistoryTeamId] = useState(null);
  const [teamHistories, setTeamHistories] = useState({});
  const teamsToPrepare = teams.filter((team) => team.active
    ? team.availabilityStatus !== "AVAILABLE" && team.activeAssignmentCount === 0
    : team.activeMemberCount >= 5 && team.leaderMemberId && team.activeAssignmentCount === 0
      && team.members.some((member) => member.id === team.leaderMemberId && member.active));

  const load = useCallback(async () => {
    setLoading(true);
    setFailed(false);
    try {
      const [teamRows, cap] = await Promise.all([
        sermsApi.get("/api/admin/rescue-teams", session.accessToken),
        sermsApi.get("/api/admin/rescue-teams/capacity", session.accessToken),
      ]);
      setTeams(teamRows);
      setCapacity(cap);
      setLeaders((current) => {
        const next = { ...current };
        teamRows.forEach((team) => {
          if (!next[team.id] && team.leaderMemberId) next[team.id] = String(team.leaderMemberId);
        });
        return next;
      });
    } catch {
      setFailed(true);
    } finally {
      setLoading(false);
    }
  }, [session.accessToken]);

  useEffect(() => { load(); }, [load]);

  async function createTeam(event) {
    event.preventDefault();
    setCreating(true);
    setNotice(null);
    try {
      await sermsApi.post("/api/admin/rescue-teams", teamDraft, session.accessToken);
      setTeamDraft({ name: "", district: "" });
      setNotice({ success: true, text: t("workspace.teamManagementSaved") });
      await load();
    } catch (error) {
      setNotice({ success: false, text: workspaceErrorText(error, t, "teamManagementFailed") });
    } finally {
      setCreating(false);
    }
  }

  async function updateTeam(team, action, body) {
    setBusyTeamId(team.id);
    setNotice(null);
    try {
      const path = action === "activation" ? "activation" : "availability";
      await sermsApi.patch(`/api/admin/rescue-teams/${team.id}/${path}`, body, session.accessToken);
      setNotice({ success: true, text: t("workspace.teamManagementSaved") });
      await load();
    } catch (error) {
      setNotice({ success: false, text: workspaceErrorText(error, t, "teamManagementFailed") });
    } finally {
      setBusyTeamId(null);
    }
  }

  async function appointLeader(team) {
    setBusyTeamId(team.id);
    setNotice(null);
    try {
      await sermsApi.patch(`/api/admin/rescue-teams/${team.id}/leader`, { memberId: Number(leaders[team.id]) }, session.accessToken);
      setNotice({ success: true, text: t("workspace.teamManagementSaved") });
      await load();
    } catch (error) {
      setNotice({ success: false, text: workspaceErrorText(error, t, "teamManagementFailed") });
    } finally {
      setBusyTeamId(null);
    }
  }

  async function removeMember(team, member) {
    setBusyTeamId(team.id);
    setNotice(null);
    try {
      await sermsApi.delete(`/api/admin/rescue-teams/${team.id}/members/${member.id}`, session.accessToken);
      setNotice({ success: true, text: t("workspace.applications.memberRemoved") });
      await load();
    } catch (error) {
      setNotice({ success: false, text: workspaceErrorText(error, t, "teamManagementFailed") });
    } finally {
      setBusyTeamId(null);
    }
  }

  async function toggleTeamHistory(team) {
    if (openHistoryTeamId === team.id) {
      setOpenHistoryTeamId(null);
      return;
    }
    setOpenHistoryTeamId(team.id);
    if (teamHistories[team.id]) return;
    try {
      const history = await sermsApi.get(`/api/admin/rescue-teams/${team.id}/assignment-history`, session.accessToken);
      setTeamHistories((current) => ({ ...current, [team.id]: history }));
    } catch (error) {
      setNotice({ success: false, text: workspaceErrorText(error, t, "teamManagementFailed") });
      setOpenHistoryTeamId(null);
    }
  }

  return (
    <section className="workspace-panel animate-rise-in team-management-panel">
      <header className="workspace-panel-heading">
        <span className="auth-eyebrow"><Users size={14} />{t("nav.teamManagement")}</span>
        <h1>{t("workspace.teamManagementTitle")}</h1>
        <p>{t("workspace.teamManagementHelp")}</p>
      </header>

      {notice && <p className={`auth-alert ${notice.success ? "is-success" : "is-error"}`} role={notice.success ? "status" : "alert"}>{notice.success ? <CheckCircle2 size={16} /> : <AlertCircle size={16} />}{notice.text}</p>}
      {capacity && <div className="team-capacity-grid" aria-label={t("workspace.teamCapacity")}>
        <CapacityCard label={t("workspace.teamCapacity")} value={`${capacity.totalTeams} / 20`} />
        <CapacityCard label={t("workspace.memberCapacity")} value={capacity.totalMembers} />
        <CapacityCard label={t("workspace.activeTeams")} value={capacity.activeTeams} />
        <CapacityCard label={t("workspace.availableTeams")} value={capacity.availableTeams} />
        <CapacityCard label={t("workspace.busyTeams")} value={capacity.busyTeams} />
      </div>}

      {capacity?.availableTeams === 0 && teams.length > 0 && <div className="team-readiness-notice" role="status">
        <div><strong>{t("workspace.noAvailableTeamsTitle")}</strong><p>{teamsToPrepare.length > 0 ? t("workspace.readyTeamsActivateHint") : t("workspace.noReadyTeamsHint")}</p></div>
        {teamsToPrepare.map((team) => <button key={team.id} type="button" className="workspace-primary-action" disabled={busyTeamId === team.id} onClick={() => updateTeam(team, team.active ? "availability" : "activation", team.active ? { status: "AVAILABLE" } : { active: true, leaderMemberId: team.leaderMemberId })}>{t(team.active ? "workspace.setTeamAvailable" : "workspace.activateTeam")}: {team.name}</button>)}
      </div>}

      <form className="team-create-form" onSubmit={createTeam}>
        <div className="team-section-heading"><ShieldCheck size={17} /><h2>{t("workspace.teamCreateTitle")}</h2></div>
        <div className="team-create-fields">
          <AuthTextField id="newTeamName" label={t("workspace.teamName")} value={teamDraft.name} onChange={(event) => setTeamDraft((current) => ({ ...current, name: event.target.value }))} maxLength={100} />
          <AuthTextField id="newTeamDistrict" label={t("workspace.teamDistrict")} value={teamDraft.district} onChange={(event) => setTeamDraft((current) => ({ ...current, district: event.target.value }))} maxLength={100} />
          <button className="workspace-primary-action" type="submit" disabled={creating || !teamDraft.name.trim() || !teamDraft.district.trim() || capacity?.totalTeams >= 20}><Plus size={15} />{t("workspace.createTeam")}</button>
        </div>
      </form>

      {loading && <p className="dashboard-inline-state" role="status">{t("workspace.loading")}</p>}
      {failed && <div className="dashboard-inline-error" role="alert"><AlertCircle size={17} />{t("workspace.loadError")}<button type="button" onClick={load}>{t("workspace.retry")}</button></div>}
      {!loading && !failed && teams.length === 0 && <p className="dashboard-empty-state">{t("workspace.noTeamsYet")}</p>}
      {!loading && !failed && <ul className="team-management-list">{teams.map((team) => (
        <li className="team-management-card" key={team.id}>
          <header className="team-management-card-heading">
            <div><span className="workspace-report-id">#{team.id} · {team.district}</span><h2>{team.name}</h2></div>
            <span className={`team-state-badge${team.active ? " is-active" : ""}`}>{t(`workspace.teamStatus.${team.teamStatus}`)}</span>
          </header>
          <div className="team-management-meta">
            <span>{t("workspace.teamAvailabilityLabel")}: {t(`workspace.teamAvailability.${team.availabilityStatus}`)}</span>
            <span>{t("workspace.teamMemberCount")}: {team.activeMemberCount}/{team.memberLimit}</span>
            <span>{t("workspace.teamWorkload")}: {team.activeAssignmentCount}</span>
            {team.leaderName && <span>{t("workspace.teamLeader")}: {team.leaderName}</span>}
          </div>
          {team.members.length === 0 ? <p className="dashboard-empty-state">{t("workspace.teamNoMembers")}</p> : <ul className="team-member-list">{team.members.map((member) => <li key={member.id}>
            <span><strong>{member.fullName}</strong><small>@{member.username} · {member.email} · {member.mobileNumber}</small></span>
            <span className="team-member-controls">
              {member.teamLeader && <span className="team-leader-tag">{t("workspace.teamLeader")}</span>}
              {member.active && !member.teamLeader && <button type="button" className="workspace-danger-action"
                disabled={busyTeamId === team.id || (team.active && team.activeMemberCount <= 5)}
                onClick={() => removeMember(team, member)}>{t("workspace.applications.removeMember")}</button>}
            </span>
          </li>)}</ul>}
          {team.active && team.activeMemberCount <= 5 && <p className="auth-field-hint">{t("workspace.minimumMembersRemovalHint")}</p>}
          <div className="team-current-assignments">
            <h3>{t("workspace.currentAssignments")}</h3>
            {team.activeAssignments.length === 0 ? <p>{t("workspace.noActiveAssignments")}</p> : <ul>{team.activeAssignments.map((assignment) => <li key={assignment.emergencyId}><strong>#{assignment.emergencyId} · {assignment.title}</strong><span>{t(`workspace.statuses.${assignment.status}`)} · {t(`workspace.priorities.${assignment.priority}`)}</span></li>)}</ul>}
          </div>
          {team.activeMemberCount < team.memberLimit && <MemberRegistrationForm
            team={team}
            token={session.accessToken}
            onSaved={async () => { setNotice({ success: true, text: t("workspace.teamManagementSaved") }); await load(); }}
            onError={(error) => setNotice({ success: false, text: workspaceErrorText(error, t, "teamManagementFailed") })}
          />}
          {team.activeMemberCount > 0 && <div className="team-activation-control">
            <label htmlFor={`team-leader-${team.id}`}>{t("workspace.selectTeamLeader")}</label>
            <select id={`team-leader-${team.id}`} value={leaders[team.id] || ""} onChange={(event) => setLeaders((current) => ({ ...current, [team.id]: event.target.value }))}>
              <option value="">{t("workspace.selectTeamLeader")}</option>
              {team.members.filter((member) => member.active).map((member) => <option key={member.id} value={member.id}>{member.fullName} · @{member.username}</option>)}
            </select>
            <button type="button" className="workspace-secondary-action" disabled={!leaders[team.id] || busyTeamId === team.id || String(team.leaderMemberId) === leaders[team.id]} onClick={() => appointLeader(team)}>{t("workspace.appointLeader")}</button>
          </div>}
          <div className="workspace-action-row team-management-actions">
            {!team.active && team.activeMemberCount >= 5 && <button type="button" className="workspace-primary-action" disabled={!leaders[team.id] || busyTeamId === team.id} onClick={() => updateTeam(team, "activation", { active: true, leaderMemberId: Number(leaders[team.id]) })}>{t("workspace.activateTeam")}</button>}
            {team.active && <>
              <button type="button" className="workspace-danger-action" disabled={busyTeamId === team.id || team.activeAssignmentCount > 0} onClick={() => updateTeam(team, "activation", { active: false, leaderMemberId: team.leaderMemberId })}>{t("workspace.deactivateTeam")}</button>
              {team.availabilityStatus !== "BUSY" && <button type="button" className="workspace-secondary-action" disabled={busyTeamId === team.id || team.activeAssignmentCount > 0} onClick={() => updateTeam(team, "availability", { status: team.availabilityStatus === "AVAILABLE" ? "UNAVAILABLE" : "AVAILABLE" })}>{t(team.availabilityStatus === "AVAILABLE" ? "workspace.setTeamUnavailable" : "workspace.setTeamAvailable")}</button>}
            </>}
          </div>
          <div className="workspace-history team-assignment-history">
            <button type="button" className="workspace-history-toggle" onClick={() => toggleTeamHistory(team)}>{t(openHistoryTeamId === team.id ? "workspace.hideTeamHistory" : "workspace.teamAssignmentHistory")}</button>
            {openHistoryTeamId === team.id && <ol className="workspace-timeline">{(teamHistories[team.id] || []).length === 0 ? <li>{t("workspace.teamHistoryEmpty")}</li> : teamHistories[team.id].map((item) => <li key={item.id}><strong>#{item.emergencyId} · {t(`workspace.assignmentActions.${item.action}`)} · {item.teamName}</strong><span>{item.adminUsername} · {new Intl.DateTimeFormat(language === "bn" ? "bn-BD" : "en", { dateStyle: "medium", timeStyle: "short" }).format(new Date(item.performedAt))}</span>{item.previousTeamName && <span>{t("workspace.previousTeam")}: {item.previousTeamName}</span>}</li>)}</ol>}
          </div>
        </li>
      ))}</ul>}
    </section>
  );
}

function CapacityCard({ label, value }) {
  return <article className="team-capacity-card"><span>{label}</span><strong>{value}</strong></article>;
}

function MemberRegistrationForm({ team, token, onSaved, onError }) {
  const { t } = usePreferences();
  const [values, setValues] = useState(emptyMember);
  const [saving, setSaving] = useState(false);

  async function submit(event) {
    event.preventDefault();
    setSaving(true);
    try {
      await sermsApi.post(`/api/admin/rescue-teams/${team.id}/members`, values, token);
      setValues(emptyMember);
      await onSaved();
    } catch (error) {
      onError(error);
    } finally {
      setSaving(false);
    }
  }

  return <form className="team-member-form" onSubmit={submit}>
    <h3>{t("workspace.teamMemberForm")}</h3>
    <div className="team-member-fields">
      <AuthTextField id={`member-name-${team.id}`} label={t("workspace.teamMemberFullName")} value={values.fullName} onChange={(event) => setValues((current) => ({ ...current, fullName: event.target.value }))} maxLength={100} />
      <AuthTextField id={`member-username-${team.id}`} label={t("workspace.teamMemberUsername")} value={values.username} onChange={(event) => setValues((current) => ({ ...current, username: event.target.value }))} maxLength={40} />
      <AuthTextField id={`member-email-${team.id}`} label={t("workspace.teamMemberEmail")} type="email" value={values.email} onChange={(event) => setValues((current) => ({ ...current, email: event.target.value }))} maxLength={254} />
      <AuthTextField id={`member-mobile-${team.id}`} label={t("workspace.teamMemberMobile")} value={values.mobileNumber} onChange={(event) => setValues((current) => ({ ...current, mobileNumber: event.target.value }))} inputMode="tel" pattern="(?:01[0-9]{9}|\+?8801[0-9]{9})" maxLength={14} />
      <AuthTextField id={`member-password-${team.id}`} label={t("workspace.teamMemberPassword")} type="password" value={values.password} onChange={(event) => setValues((current) => ({ ...current, password: event.target.value }))} autoComplete="new-password" pattern="(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}" maxLength={72} hint={t("workspace.teamMemberPasswordHint")} />
      <button type="submit" className="workspace-secondary-action" disabled={saving || !values.fullName.trim() || !values.username.trim() || !values.email.trim() || !values.mobileNumber.trim() || !values.password}>{t("workspace.registerMember")}</button>
    </div>
    <p className="auth-field-hint">{t("workspace.teamCapacityHint")}</p>
  </form>;
}

export default RescueTeamManagement;
