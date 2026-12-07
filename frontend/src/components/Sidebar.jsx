import Icon from "./Icon.jsx";
import { usePreferences } from "../contexts/PreferencesContext.jsx";

function itemsForRole(role, teamLeader) {
  const common = [{ key: "home", icon: "home" }, { key: "dashboard", icon: "dashboard" }];
  if (role === "ADMIN") return [...common, { key: "emergencyQueue", icon: "users" }, { key: "teamManagement", icon: "users" }, { key: "teamList", icon: "clipboard" }, { key: "rescueTeamApplications", icon: "clipboard" }, { key: "adminManagement", icon: "shield" }, { key: "notifications", icon: "bell" }, { key: "profile", icon: "user" }];
  if (role === "RESCUE_TEAM") return [...common, { key: "rescueAssignments", icon: "clipboard" }, ...(teamLeader ? [{ key: "teamLeadership", icon: "users" }, { key: "memberManagement", icon: "users" }] : []), { key: "notifications", icon: "bell" }, { key: "profile", icon: "user" }];
  return [...common, { key: "reportEmergency", icon: "reportEmergency" }, { key: "myReports", icon: "clipboard" }, { key: "notifications", icon: "bell" }, { key: "profile", icon: "user" }];
}

function Sidebar({ activePage, onNavigate, collapsed, onToggleCollapse, mobileOpen, onClose, role, teamLeader }) {
  const { t } = usePreferences();
  const items = itemsForRole(role, teamLeader);

  return (
    <>
      {mobileOpen && <button type="button" className="dashboard-sidebar-backdrop" aria-label={t("nav.closeMenu")} onClick={onClose} />}
      <aside className={`dashboard-sidebar${collapsed ? " is-collapsed" : ""}${mobileOpen ? " is-mobile-open" : ""}`} aria-label={t("nav.mainMenu")}>
        <div className="dashboard-sidebar-heading">
          <Icon name="menu" size={15} />
          <span className="dashboard-sidebar-label">{t("nav.mainMenu")}</span>
          <button type="button" className="dashboard-sidebar-collapse" onClick={onToggleCollapse} aria-label={t("nav.toggleSidebar")} title={t("nav.toggleSidebar")}>
            <Icon name="menu" size={16} />
          </button>
          <button type="button" className="dashboard-sidebar-close" onClick={onClose} aria-label={t("nav.closeMenu")}>
            <Icon name="close" size={18} />
          </button>
        </div>
        <nav className="dashboard-sidebar-nav" aria-label={t("nav.mainNavigation")}>
          {items.map((item) => (
            <button
              type="button"
              key={item.key}
              className={`dashboard-sidebar-link${activePage === item.key ? " is-active" : ""}`}
              aria-current={activePage === item.key ? "page" : undefined}
              title={t(`nav.${item.key}`)}
              onClick={() => onNavigate(item.key)}
            >
              <Icon name={item.icon} size={16} />
              <span className="dashboard-sidebar-label">{t(`nav.${item.key}`)}</span>
            </button>
          ))}
        </nav>
      </aside>
    </>
  );
}

export default Sidebar;
