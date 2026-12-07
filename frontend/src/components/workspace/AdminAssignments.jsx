import { useCallback, useEffect, useState } from "react";
import { AlertCircle, ArrowRight, CheckCircle2, Clock3, MapPin, Search, Users } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import EmergencyMap from "./EmergencyMap.jsx";
import { workspaceErrorText } from "./workspaceErrorText.js";

const statuses = ["ALL", "PENDING", "APPROVED", "REJECTED", "ASSIGNED", "ACCEPTED", "IN_PROGRESS", "RESOLVED"];
const priorities = ["LOW", "MEDIUM", "HIGH", "CRITICAL"];

function formatTime(value, language) {
  return new Intl.DateTimeFormat(language === "bn" ? "bn-BD" : "en", { dateStyle: "medium", timeStyle: "short" }).format(new Date(value));
}

function AdminAssignments({ session, onManageTeams }) {
  const { t, language } = usePreferences();
  const [emergencies, setEmergencies] = useState([]);
  const [teams, setTeams] = useState([]);
  const [selectedTeams, setSelectedTeams] = useState({});
  const [rejectionReasons, setRejectionReasons] = useState({});
  const [details, setDetails] = useState({});
  const [loading, setLoading] = useState(true);
  const [failed, setFailed] = useState(false);
  const [notice, setNotice] = useState(null);
  const [busyId, setBusyId] = useState(null);
  const [busyTeamId, setBusyTeamId] = useState(null);
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [searchInput, setSearchInput] = useState("");
  const [searchTerm, setSearchTerm] = useState("");

  const load = useCallback(async () => {
    setLoading(true);
    setFailed(false);
    try {
      const params = new URLSearchParams({ status: statusFilter });
      if (searchTerm) params.set("q", searchTerm);
      const [rows, eligibleTeams, allTeams] = await Promise.all([
        sermsApi.get(`/api/admin/emergencies?${params}`, session.accessToken),
        sermsApi.get("/api/admin/rescue-teams/eligible", session.accessToken),
        sermsApi.get("/api/admin/rescue-teams", session.accessToken),
      ]);
      const eligibleTeamIds = new Set(eligibleTeams.map((team) => team.id));
      setEmergencies(rows);
      setTeams(allTeams.map((team) => ({ ...team, canAssign: eligibleTeamIds.has(team.id) })));
    } catch {
      setFailed(true);
    } finally {
      setLoading(false);
    }
  }, [session.accessToken, statusFilter, searchTerm]);

  useEffect(() => { load(); }, [load]);

  async function runAction(row, action) {
    const emergency = row.emergency;
    setNotice(null);
    setBusyId(emergency.id);
    try {
      if (action === "approve") {
        await sermsApi.post(`/api/admin/emergencies/${emergency.id}/approve`, {}, session.accessToken);
      } else if (action === "reject") {
        const reason = (rejectionReasons[emergency.id] || "").trim();
        if (!reason) return setNotice({ type: "error", text: t("workspace.rejectionReasonRequired") });
        await sermsApi.post(`/api/admin/emergencies/${emergency.id}/reject`, { reason }, session.accessToken);
      } else if (action === "cancel") {
        await sermsApi.delete(`/api/admin/emergencies/${emergency.id}/assignment`, session.accessToken);
      } else {
        const teamId = Number(selectedTeams[emergency.id]);
        const method = emergency.status === "APPROVED" ? "post" : "put";
        await sermsApi[method](`/api/admin/emergencies/${emergency.id}/assignment`, { teamId }, session.accessToken);
      }
      setNotice({ type: "success", text: t("workspace.actionSaved") });
      setSelectedTeams((current) => ({ ...current, [emergency.id]: "" }));
      await load();
      if (details[emergency.id]) await loadDetails(emergency.id);
    } catch (error) {
      setNotice({ type: "error", text: workspaceErrorText(error, t) });
    } finally {
      setBusyId(null);
    }
  }

  async function setPriority(emergency, priority) {
    setBusyId(emergency.id);
    setNotice(null);
    try {
      await sermsApi.patch(`/api/admin/emergencies/${emergency.id}/priority`, { priority }, session.accessToken);
      setNotice({ type: "success", text: t("workspace.actionSaved") });
      await load();
      if (details[emergency.id]) await loadDetails(emergency.id);
    } catch (error) {
      setNotice({ type: "error", text: workspaceErrorText(error, t) });
    } finally {
      setBusyId(null);
    }
  }

  async function makeTeamAvailable(team) {
    setBusyTeamId(team.id);
    setNotice(null);
    try {
      if (team.active) {
        await sermsApi.patch(`/api/admin/rescue-teams/${team.id}/availability`, { status: "AVAILABLE" }, session.accessToken);
      } else {
        await sermsApi.patch(`/api/admin/rescue-teams/${team.id}/activation`, { active: true, leaderMemberId: team.leaderMemberId }, session.accessToken);
      }
      setNotice({ type: "success", text: t("workspace.teamManagementSaved") });
      await load();
    } catch (error) {
      setNotice({ type: "error", text: workspaceErrorText(error, t, "workspace.teamManagementFailed") });
    } finally {
      setBusyTeamId(null);
    }
  }

  async function loadDetails(emergencyId) {
    try {
      const value = await sermsApi.get(`/api/admin/emergencies/${emergencyId}`, session.accessToken);
      setDetails((current) => ({ ...current, [emergencyId]: value }));
    } catch (error) {
      setNotice({ type: "error", text: workspaceErrorText(error, t) });
    }
  }

  async function toggleDetails(emergencyId) {
    if (details[emergencyId]) {
      setDetails((current) => ({ ...current, [emergencyId]: null }));
      return;
    }
    await loadDetails(emergencyId);
  }

  return (
    <section className="workspace-panel animate-rise-in">
      <header className="workspace-panel-heading">
        <span className="auth-eyebrow"><Users size={14} />{t("workspace.queueEyebrow")}</span>
        <h1>{t("nav.emergencyQueue")}</h1>
        <p>{t("workspace.queueHelp")}</p>
      </header>
      {notice && <p className={`auth-alert ${notice.type === "success" ? "is-success" : "is-error"}`} role={notice.type === "error" ? "alert" : "status"}>{notice.type === "success" ? <CheckCircle2 size={16} /> : <AlertCircle size={16} />}{notice.text}</p>}
      <form className="workspace-queue-controls" onSubmit={(event) => { event.preventDefault(); setSearchTerm(searchInput.trim()); }}>
        <label className="workspace-search-field"><Search size={15} /><input value={searchInput} onChange={(event) => setSearchInput(event.target.value)} placeholder={t("workspace.searchReports")} /></label>
        <button className="workspace-secondary-action" type="submit">{t("workspace.search")}</button>
        <label className="workspace-filter-field"><span>{t("workspace.filterStatus")}</span><select value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}>{statuses.map((status) => <option key={status} value={status}>{t(`workspace.statuses.${status}`)}</option>)}</select></label>
      </form>
      {loading && <p className="dashboard-inline-state" role="status">{t("workspace.loading")}</p>}
      {failed && <div className="dashboard-inline-error" role="alert"><AlertCircle size={17} />{t("workspace.loadError")}<button type="button" onClick={load}>{t("workspace.retry")}</button></div>}
      {!loading && !failed && emergencies.length === 0 && <p className="dashboard-empty-state">{t("workspace.noReports")}</p>}
      {!loading && !failed && <ul className="workspace-report-list">{emergencies.map((row) => {
        const emergency = row.emergency;
        const mayAssign = emergency.status === "APPROVED";
        const mayReassign = emergency.status === "ASSIGNED";
        const teamOptions = teams;
        const teamsToPrepare = teamOptions.filter((team) => team.active
          ? team.availabilityStatus !== "AVAILABLE" && team.activeAssignmentCount === 0
          : team.activeMemberCount >= 5 && team.leaderMemberId && team.activeAssignmentCount === 0
            && team.members.some((member) => member.id === team.leaderMemberId && member.active));
        const selectedTeam = teamOptions.find((team) => team.id === Number(selectedTeams[emergency.id]));
        const detail = details[emergency.id];
        return (
          <li className="workspace-report-card" key={emergency.id}>
            <div className="workspace-report-card-heading">
              <div><span className="workspace-report-id">#{emergency.id} · {formatTime(emergency.submittedAt, language)}</span><h2>{emergency.title}</h2><p>{t(`workspace.categories.${emergency.category}`)} · <MapPin size={13} />{emergency.location}</p></div>
              <span className={`dashboard-status-badge is-${emergency.status.toLowerCase()}`}>{t(`workspace.statuses.${emergency.status}`)}</span>
            </div>
            <div className="workspace-citizen-details"><strong>{row.citizenFullName}</strong><span>@{row.citizenUsername}</span><span>{row.citizenEmail}</span><span>{row.citizenMobileNumber}</span><span>{t("workspace.contactNumber")}: {emergency.contactNumber}</span></div>
            <p className="workspace-report-description">{emergency.description}</p>
            <div className="workspace-admin-meta"><span>{t("workspace.assignedTeam")}: {emergency.assignedTeamName || t("workspace.noneAssigned")}</span><label>{t("workspace.priority")}<select value={emergency.priority} disabled={busyId === emergency.id || ["RESOLVED", "REJECTED"].includes(emergency.status)} onChange={(event) => setPriority(emergency, event.target.value)}>{priorities.map((priority) => <option key={priority}>{priority}</option>)}</select></label></div>
            {emergency.status === "PENDING" && <div className="workspace-review-actions"><button type="button" className="workspace-primary-action" disabled={busyId === emergency.id} onClick={() => runAction(row, "approve")}>{t("workspace.approveEmergency")}</button><div className="workspace-rejection-control"><textarea aria-label={t("workspace.rejectionReason")} placeholder={t("workspace.rejectionReason")} value={rejectionReasons[emergency.id] || ""} maxLength={1000} onChange={(event) => setRejectionReasons((current) => ({ ...current, [emergency.id]: event.target.value }))} rows={2} /><button type="button" className="workspace-danger-action" disabled={busyId === emergency.id || !(rejectionReasons[emergency.id] || "").trim()} onClick={() => runAction(row, "reject")}>{t("workspace.rejectEmergency")}</button></div></div>}
            {(mayAssign || mayReassign) && <div className="workspace-assignment-control"><label htmlFor={`team-${emergency.id}`}>{t(mayAssign ? "workspace.eligibleTeams" : "workspace.reassignTeam")}</label><select id={`team-${emergency.id}`} value={selectedTeams[emergency.id] || ""} onChange={(event) => setSelectedTeams((current) => ({ ...current, [emergency.id]: event.target.value }))}><option value="">{t("workspace.selectTeam")}</option>{teamOptions.map((team) => <option value={team.id} key={team.id} disabled={!team.canAssign}>#{team.id} · {team.name} · {team.district} · {team.leaderName || t("workspace.teamListNoLeader")} · {team.activeMemberCount}/5 · {t(`workspace.teamAvailability.${team.availabilityStatus}`)} · {t("workspace.teamWorkload")}: {team.activeAssignmentCount}{team.canAssign ? "" : ` · ${t("workspace.teamNotAssignable")}`}</option>)}</select>
              {teamOptions.length === 0 && <p className="workspace-field-hint">{t("workspace.noTeamsYet")}</p>}
              {teamOptions.length > 0 && !teamOptions.some((team) => team.canAssign) && <div className="workspace-field-hint workspace-no-eligible-teams"><p>{t("workspace.noAssignableTeams")}</p>{teamsToPrepare.map((team) => <button key={team.id} type="button" className="workspace-primary-action" disabled={busyTeamId === team.id} onClick={() => makeTeamAvailable(team)}>{t(team.active ? "workspace.setTeamAvailable" : "workspace.activateTeam")}: {team.name}</button>)}<button type="button" className="workspace-secondary-action" onClick={onManageTeams}>{t("workspace.manageTeams")} <ArrowRight size={14} /></button></div>}
              {selectedTeam?.canAssign && <div className="workspace-selected-team"><strong>{t("workspace.teamLeader")}: {selectedTeam.leaderName || t("workspace.teamListNoLeader")}</strong><span>{t("workspace.teamMembers")}: {selectedTeam.members.filter((member) => member.active).map((member) => member.fullName).join(", ")}</span><span>{t("workspace.teamWorkload")}: {selectedTeam.activeAssignmentCount}</span></div>}
              <div className="workspace-action-row"><button type="button" className="workspace-primary-action" disabled={!selectedTeam?.canAssign || busyId === emergency.id} onClick={() => runAction(row, "assign")}>{t(mayAssign ? "workspace.assignTeam" : "workspace.reassignTeam")}</button>{mayReassign && <button type="button" className="workspace-danger-action" disabled={busyId === emergency.id} onClick={() => runAction(row, "cancel")}>{t("workspace.cancelAssignment")}</button>}</div></div>}
            <div className="workspace-history"><button type="button" className="workspace-history-toggle" onClick={() => toggleDetails(emergency.id)}><Clock3 size={14} />{t(detail ? "workspace.hideDetails" : "workspace.viewDetails")}</button>
              {detail && <div className="workspace-admin-details"><EmergencyMap latitude={emergency.latitude} longitude={emergency.longitude} title={emergency.title} />
                {emergency.rejectionReason && <p className="workspace-rejection-note"><strong>{t("workspace.rejectionReason")}:</strong> {emergency.rejectionReason}</p>}
                <h3>{t("workspace.statusTimeline")}</h3><ol className="workspace-timeline">{detail.statusHistory.map((item) => <li key={item.id}><strong>{t(`workspace.statuses.${item.status}`)}</strong><span>{item.changedBy} · {formatTime(item.changedAt, language)}</span>{item.note && <p>{item.note}</p>}</li>)}</ol>
                {detail.progressUpdates.length > 0 && <><h3>{t("workspace.progressHistory")}</h3><ol className="workspace-timeline">{detail.progressUpdates.map((item) => <li key={item.id}><strong>{t(`workspace.statuses.${item.status}`)}</strong><span>{item.updatedBy} · {formatTime(item.updatedAt, language)}</span><p>{item.note}</p></li>)}</ol></>}
                {detail.assignmentHistory.length > 0 && <><h3>{t("workspace.assignmentHistory")}</h3><ol className="workspace-timeline">{detail.assignmentHistory.map((item) => <li key={item.id}><strong>{t(`workspace.assignmentActions.${item.action}`)} · {item.teamName}</strong><span>{item.adminUsername} · {formatTime(item.performedAt, language)}</span></li>)}</ol></>}
              </div>}
            </div>
          </li>
        );
      })}</ul>}
    </section>
  );
}

export default AdminAssignments;
