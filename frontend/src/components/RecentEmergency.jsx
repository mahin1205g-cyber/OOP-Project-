import { usePreferences } from "../contexts/PreferencesContext.jsx";

function RecentEmergency({ emergencies }) {
  const { t } = usePreferences();

  return (
    <section className="dashboard-recent-card" aria-labelledby="recent-emergency-title">
      <h2 id="recent-emergency-title">{t("dashboard.recentEmergency")}</h2>
      <ul>
        {emergencies.map((emergency) => (
          <li key={emergency.id}>
            <span className="dashboard-emergency-title">{emergency.title} — {emergency.location}</span>
            <span className={`dashboard-status-badge is-${emergency.status === "RESOLVED" ? "resolved" : emergency.status === "REJECTED" ? "rejected" : "review"}`}>{t(`workspace.statuses.${emergency.status}`)}</span>
          </li>
        ))}
      </ul>
    </section>
  );
}

export default RecentEmergency;
