import Icon from "./Icon.jsx";
import { usePreferences } from "../contexts/PreferencesContext.jsx";

function ThemeToggle() {
  const { theme, setTheme, t } = usePreferences();
  const isDark = theme === "dark";

  return (
    <button
      type="button"
      className="dashboard-header-control dashboard-icon-control"
      aria-label={t(isDark ? "nav.switchToLight" : "nav.switchToDark")}
      aria-pressed={isDark}
      title={t(isDark ? "nav.switchToLight" : "nav.switchToDark")}
      onClick={() => setTheme(isDark ? "light" : "dark")}
    >
      <Icon name={isDark ? "sun" : "moon"} size={19} />
    </button>
  );
}

export default ThemeToggle;
