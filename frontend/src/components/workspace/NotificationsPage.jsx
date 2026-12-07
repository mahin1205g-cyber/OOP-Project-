import { useCallback, useEffect, useState } from "react";
import { AlertCircle, Bell, CheckCheck, Clock3 } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";

const translations = {
  NEW_EMERGENCY: "newEmergency",
  EMERGENCY_APPROVED: "emergencyApproved",
  EMERGENCY_REJECTED: "emergencyRejected",
  TEAM_ASSIGNED: "teamAssigned",
  TEAM_REASSIGNED: "teamReassigned",
  ASSIGNMENT_ACCEPTED: "assignmentAccepted",
  RESCUE_STARTED: "rescueStarted",
  EMERGENCY_RESOLVED: "emergencyResolved",
};

function NotificationsPage({ session }) {
  const { t, language } = usePreferences();
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [failed, setFailed] = useState(false);
  const [readError, setReadError] = useState(false);
  const [busyId, setBusyId] = useState(null);

  const load = useCallback(async () => {
    setLoading(true);
    setFailed(false);
    try {
      setNotifications(await sermsApi.get("/api/notifications", session.accessToken));
    } catch {
      setFailed(true);
    } finally {
      setLoading(false);
    }
  }, [session.accessToken]);

  useEffect(() => { load(); }, [load]);

  async function markRead(item) {
    if (item.read) return;
    setBusyId(item.id);
    setReadError(false);
    try {
      await sermsApi.patch(`/api/notifications/${item.id}/read`, {}, session.accessToken);
      setNotifications((current) => current.map((notification) => notification.id === item.id
        ? { ...notification, read: true }
        : notification));
    } catch {
      setReadError(true);
    } finally {
      setBusyId(null);
    }
  }

  const unreadCount = notifications.filter((item) => !item.read).length;
  return (
    <section className="workspace-panel animate-rise-in">
      <header className="workspace-panel-heading"><span className="auth-eyebrow"><Bell size={14} />SERMS</span><h1>{t("nav.notifications")}</h1><p>{t("workspace.unreadCount").replace("{count}", String(unreadCount))}</p></header>
      {loading && <p className="dashboard-inline-state" role="status">{t("workspace.loading")}</p>}
      {failed && <div className="dashboard-inline-error" role="alert"><AlertCircle size={17} />{t("workspace.loadError")}<button type="button" onClick={load}>{t("workspace.retry")}</button></div>}
      {readError && <p className="auth-alert is-error" role="alert">{t("workspace.markReadFailed")}</p>}
      {!loading && !failed && notifications.length === 0 && <p className="dashboard-empty-state">{t("workspace.noNotifications")}</p>}
      {!loading && !failed && <ul className="workspace-notification-list">{notifications.map((item) => {
        const contentKey = translations[item.type];
        return <li className={`workspace-notification-card${item.read ? " is-read" : " is-unread"}`} key={item.id}>
          <div className="workspace-notification-icon"><Bell size={17} /></div>
          <div className="workspace-notification-body"><div className="workspace-notification-heading"><h2>{contentKey ? t(`workspace.notificationMessages.${contentKey}.title`) : item.title}</h2>{!item.read && <span className="workspace-unread-dot" aria-label={t("workspace.unread")} />}</div>
            <p>{contentKey ? t(`workspace.notificationMessages.${contentKey}.body`) : item.message}</p>
            <span className="workspace-notification-time"><Clock3 size={13} />{new Intl.DateTimeFormat(language === "bn" ? "bn-BD" : "en", { dateStyle: "medium", timeStyle: "short" }).format(new Date(item.createdAt))}{item.emergencyId && ` · #${item.emergencyId}`}</span>
          </div>
          {!item.read && <button type="button" className="workspace-history-toggle" disabled={busyId === item.id} onClick={() => markRead(item)}><CheckCheck size={15} />{t("workspace.markRead")}</button>}
        </li>;
      })}</ul>}
    </section>
  );
}

export default NotificationsPage;
