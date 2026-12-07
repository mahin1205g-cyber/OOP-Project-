import Icon from "./Icon.jsx";
import { usePreferences } from "../contexts/PreferencesContext.jsx";

function LanguageSwitcher() {
  const { language, setLanguage, t } = usePreferences();
  const nextLanguage = language === "en" ? "bn" : "en";

  return (
    <button
      type="button"
      className="dashboard-header-control dashboard-language-control"
      aria-label={t("nav.switchLanguage")}
      title={t("nav.switchLanguage")}
      onClick={() => setLanguage(nextLanguage)}
    >
      <Icon name="globe" size={16} />
      <span>{language === "en" ? "EN" : "বাংলা"}</span>
    </button>
  );
}

export default LanguageSwitcher;
