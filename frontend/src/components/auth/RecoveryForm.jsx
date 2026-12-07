import { useState } from "react";
import { CircleAlert, KeyRound, Mail, ShieldCheck } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import AuthTextField from "./AuthTextField.jsx";
import PasswordField from "./PasswordField.jsx";
import { apiErrorText } from "./authFormUtils.js";

const strongPassword = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}$/;

function RecoveryForm({ mode, onNavigate }) {
  const { t } = usePreferences();
  const [tab, setTab] = useState(mode === "recovery-username" ? "username" : "password");
  const [contact, setContact] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [passwordRecovered, setPasswordRecovered] = useState(false);
  const [recoveredUsername, setRecoveredUsername] = useState("");

  async function submitRecovery(event) {
    event.preventDefault();
    setLoading(true);
    setError(null);
    try {
      if (tab === "password") {
        if (!strongPassword.test(newPassword)) {
          setError({ code: "LOCAL_WEAK_PASSWORD" });
          return;
        }
        if (newPassword !== confirmPassword) {
          setError({ code: "LOCAL_PASSWORD_MISMATCH" });
          return;
        }
        await sermsApi.requestPasswordRecovery({
          registeredEmailOrMobile: contact,
          newPassword,
          confirmPassword,
        });
        setPasswordRecovered(true);
      } else {
        const response = await sermsApi.requestUsernameRecovery({
          registeredEmailOrMobile: contact,
        });
        setRecoveredUsername(response.username);
      }
    } catch (requestError) {
      setError(requestError);
    } finally {
      setLoading(false);
    }
  }

  const recoveryErrorText = error?.code === "LOCAL_WEAK_PASSWORD"
    ? t("auth.register.weakPassword")
    : error?.code === "LOCAL_PASSWORD_MISMATCH"
      ? t("auth.register.passwordMismatch")
      : apiErrorText(error, t);
  const completed = passwordRecovered || Boolean(recoveredUsername);

  return (
    <div className="auth-form-content animate-rise-in">
      <div className="auth-form-heading">
        <span className="auth-eyebrow"><KeyRound size={14} />SERMS</span>
        <h2>{t("auth.recovery.title")}</h2>
        <p>{t("auth.recovery.subtitle")}</p>
      </div>
      <div className="auth-recovery-tabs" role="tablist" aria-label={t("auth.recovery.title")}>
        <button type="button" role="tab" aria-selected={tab === "password"} className={tab === "password" ? "is-active" : ""}
          onClick={() => { setTab("password"); setError(null); setPasswordRecovered(false); setRecoveredUsername(""); }}>
          {t("auth.recovery.passwordTab")}
        </button>
        <button type="button" role="tab" aria-selected={tab === "username"} className={tab === "username" ? "is-active" : ""}
          onClick={() => { setTab("username"); setError(null); setPasswordRecovered(false); setRecoveredUsername(""); }}>
          {t("auth.recovery.usernameTab")}
        </button>
      </div>
      {error && <p className="auth-alert is-error" role="alert"><CircleAlert size={17} />{recoveryErrorText}</p>}
      {passwordRecovered && <p className="auth-alert is-success" role="status"><ShieldCheck size={17} />{t("auth.recovery.resetComplete")}</p>}
      {recoveredUsername && <p className="auth-alert is-success" role="status"><ShieldCheck size={17} />{t("auth.recovery.usernameVerified").replace("{username}", recoveredUsername)}</p>}
      {!completed && <form className="auth-form" onSubmit={submitRecovery} noValidate>
        <AuthTextField id="recoveryContact" label={t("auth.recovery.registeredContact")} Icon={Mail} value={contact}
          onChange={(event) => setContact(event.target.value)} autoComplete="email" maxLength={254} />
        {tab === "password" && <>
          <PasswordField id="recoveryNewPassword" label={t("auth.recovery.newPassword")} value={newPassword}
            onChange={(event) => setNewPassword(event.target.value)} autoComplete="new-password" hint={t("auth.register.passwordHint")} />
          <PasswordField id="recoveryConfirmPassword" label={t("auth.recovery.confirmPassword")} value={confirmPassword}
            onChange={(event) => setConfirmPassword(event.target.value)} autoComplete="new-password" />
        </>}
        <button className="auth-submit-button" type="submit" disabled={loading || !contact
          || (tab === "password" && (!newPassword || !confirmPassword))}>
          <span>{t(loading ? "auth.recovery.submitting" : tab === "password" ? "auth.recovery.requestPassword" : "auth.recovery.requestUsername")}</span>
          {!loading && <ShieldCheck size={17} />}
        </button>
      </form>}
      {completed && <button className="auth-submit-button" type="button" onClick={() => onNavigate("login")}>
        {t("auth.recovery.backToLogin")}
      </button>}
    </div>
  );
}

export default RecoveryForm;
