import { useEffect, useState } from "react";
import { ArrowRight, CircleAlert, Mail, UserRound, Users, CheckCircle2 } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import AuthTextField from "./AuthTextField.jsx";
import PasswordField from "./PasswordField.jsx";
import RoleTabs from "./RoleTabs.jsx";
import { apiErrorText } from "./authFormUtils.js";

function LoginForm({ onAuthenticated, onNavigate, adminCreated = false }) {
  const { t } = usePreferences();
  const [role, setRole] = useState(adminCreated ? "ADMIN" : "CITIZEN");
  const [adminSetupAvailable, setAdminSetupAvailable] = useState(false);
  const [usernameOrEmail, setUsernameOrEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    let active = true;
    sermsApi.get("/api/auth/admin-setup").then((status) => {
      if (active) setAdminSetupAvailable(Boolean(status.available));
    }).catch(() => {
      if (active) setAdminSetupAvailable(false);
    });
    return () => { active = false; };
  }, []);

  async function handleSubmit(event) {
    event.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const session = await sermsApi.login({ usernameOrEmail, password, selectedRole: role });
      onAuthenticated(session);
    } catch (requestError) {
      setError(requestError);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-form-content animate-rise-in">
      <div className="auth-form-heading">
        <span className="auth-eyebrow">{t("auth.login.selectedRole")}: {t(`auth.login.roles.${role}`)}</span>
        <h2>{t("auth.login.title")}</h2>
        <p>{t("auth.login.subtitle")}</p>
        {adminCreated && <p className="auth-alert is-success" role="status"><CheckCircle2 size={16} />{t("auth.createAdmin.createdNotice")}</p>}
      </div>
      <div className="auth-role-section">
        <span className="auth-section-label">{t("auth.login.roleLabel")}</span>
        <RoleTabs value={role} onChange={(nextRole) => { setRole(nextRole); setError(null); }} />
      </div>
      <form className="auth-form" onSubmit={handleSubmit} noValidate>
        {error && <p className="auth-alert is-error" role="alert"><CircleAlert size={17} />{apiErrorText(error, t)}</p>}
        <AuthTextField
          id="usernameOrEmail"
          label={t("auth.login.usernameOrEmail")}
          Icon={UserRound}
          value={usernameOrEmail}
          onChange={(event) => setUsernameOrEmail(event.target.value)}
          autoComplete="username"
          maxLength={254}
          error={error?.fieldErrors?.usernameOrEmail}
        />
        <PasswordField
          id="loginPassword"
          name="password"
          label={t("auth.login.password")}
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          autoComplete="current-password"
        />
        <div className="auth-recovery-links">
          <button type="button" onClick={() => onNavigate("recovery-password")}><Mail size={14} />{t("auth.login.forgotPassword")}</button>
          <button type="button" onClick={() => onNavigate("recovery-username")}><UserRound size={14} />{t("auth.login.forgotUsername")}</button>
        </div>
        <button type="submit" className="auth-submit-button" disabled={loading || !usernameOrEmail || !password}>
          <span>{t(loading ? "auth.login.submitting" : "auth.login.submit")}</span>
          {!loading && <ArrowRight size={17} />}
        </button>
      </form>
      {role === "CITIZEN" && <p className="auth-switch-prompt">{t("auth.login.noAccount")} <button type="button" onClick={() => onNavigate("register")}>{t("auth.login.registerLink")}</button></p>}
      {role === "RESCUE_TEAM" && <nav className="auth-application-links" aria-label={t("auth.applications.linksLabel")}>
          <button type="button" onClick={() => onNavigate("rescue-team-application")}><Users size={14} />{t("auth.applications.applyRescueTeam")}</button>
          <button type="button" onClick={() => onNavigate("team-join-application")}><Users size={14} />{t("auth.applications.applyTeamJoin")}</button>
      </nav>}
      {role === "ADMIN" && adminSetupAvailable && <nav className="auth-application-links" aria-label={t("auth.createAdmin.linkLabel")}>
        <button type="button" onClick={() => onNavigate("create-admin")}><UserRound size={14} />{t("auth.createAdmin.loginLink")}</button>
      </nav>}
    </div>
  );
}

export default LoginForm;
