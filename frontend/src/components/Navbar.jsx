import { LogOut } from "lucide-react";
import Icon from "./Icon.jsx";
import LanguageSwitcher from "./LanguageSwitcher.jsx";
import ThemeToggle from "./ThemeToggle.jsx";
import { usePreferences } from "../contexts/PreferencesContext.jsx";

function Navbar({ onOpenMenu, onHome, onOpenNotifications, sessionUser, onLogout }) {
  const { t } = usePreferences();

  return (
    <header className="dashboard-header">
      <nav className="dashboard-header-inner" aria-label={t("nav.mainNavigation")}>
        <button type="button" className="dashboard-mobile-menu" aria-label={t("nav.openMenu")} onClick={onOpenMenu}>
          <Icon name="menu" size={20} />
        </button>
        <a href="#home" onClick={(event) => { event.preventDefault(); onHome(); }} className="dashboard-brand" aria-label={t("nav.homeLogo")}>
          <Icon name="shield" size={19} />
          <span>SERMS</span>
        </a>
        <div className="dashboard-header-actions">
          <LanguageSwitcher />
          <ThemeToggle />
          <button type="button" className="dashboard-notification" aria-label={t("nav.notificationBell")} title={t("nav.notificationBell")} onClick={onOpenNotifications}>
            <Icon name="bell" size={16} />
          </button>
          {sessionUser && <span className="dashboard-user-chip"><strong>{sessionUser.username}</strong><small>{t(`auth.login.roles.${sessionUser.role}`)}</small></span>}
          {sessionUser && <button type="button" className="dashboard-logout" onClick={onLogout} aria-label={t("auth.logout")} title={t("auth.logout")}><LogOut size={16} /></button>}
        </div>
      </nav>
    </header>
  );
}

export default Navbar;
