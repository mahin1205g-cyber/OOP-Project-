import { usePreferences } from "../../contexts/PreferencesContext.jsx";

const roles = ["CITIZEN", "RESCUE_TEAM", "ADMIN"];

function RoleTabs({ value, onChange }) {
  const { t } = usePreferences();
  return (
    <div className="auth-role-group" role="group" aria-label={t("auth.login.roleLabel")}>
      {roles.map((role) => (
        <button
          type="button"
          key={role}
          className={`auth-role-tab${value === role ? " is-selected" : ""}`}
          aria-pressed={value === role}
          onClick={() => onChange(role)}
        >
          <span className={`auth-role-dot is-${role.toLowerCase()}`} />
          {t(`auth.login.roles.${role}`)}
        </button>
      ))}
    </div>
  );
}

export default RoleTabs;
