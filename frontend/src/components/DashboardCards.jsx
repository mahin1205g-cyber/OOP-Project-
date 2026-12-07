import { usePreferences } from "../contexts/PreferencesContext.jsx";

function DashboardCards({ activeCount, resolvedCount }) {
  const { t } = usePreferences();
  const cards = [
    { key: "activeReports", count: activeCount, tone: "active" },
    { key: "resolved", count: resolvedCount, tone: "resolved" },
  ];

  return (
    <section className="dashboard-summary-grid" aria-label={t("dashboard.title")}>
      {cards.map((card) => (
        <article className={`dashboard-summary-card is-${card.tone}`} key={card.key}>
          <p className="dashboard-summary-count">{card.count}</p>
          <h3>{t(`workspace.${card.key}`)}</h3>
        </article>
      ))}
    </section>
  );
}

export default DashboardCards;
