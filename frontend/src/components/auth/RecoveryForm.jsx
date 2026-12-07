import { useState } from "react";
import { CircleAlert, KeyRound, Mail, ShieldCheck, UserRound } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import AuthTextField from "./AuthTextField.jsx";
import PasswordField from "./PasswordField.jsx";
import { apiErrorText } from "./authFormUtils.js";

const strongPassword = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}$/;

function RecoveryForm({ mode, token, onNavigate }) {
  const { t } = usePreferences();
  const [tab, setTab] = useState(mode === "recovery-username" ? "username" : "password");
  const [registeredUsername, setRegisteredUsername] = useState("");
  const [fullName, setFullName] = useState("");
  const [contact, setContact] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [notice, setNotice] = useState(null);
  const [recoveredUsername, setRecoveredUsername] = useState("");

  async function submitRecovery(event) {
    event.preventDefault();
    setLoading(true);
    setError(null);
    setNotice(null);
    try {
      if (tab === "password") {
        await sermsApi.requestPasswordRecovery({ registeredUsername, registeredEmailOrMobile: contact });
      } else {
        await sermsApi.requestUsernameRecovery({ fullName, registeredEmailOrMobile: contact });
      }
      setNotice({ kind: "generic" });
    } catch (requestError) {
      if (requestError.status === 503 || requestError.data?.deliveryConfigured === false) {
        setNotice({ kind: "delivery-unavailable" });
      } else {
        setError(requestError);
      }
    } finally {
      setLoading(false);
    }
  }

  async function submitPasswordReset(event) {
    event.preventDefault();
    setError(null);
    setNotice(null);
    if (!strongPassword.test(newPassword)) {
      setError({ code: "LOCAL_WEAK_PASSWORD" });
      return;
    }
    if (newPassword !== confirmPassword) {
      setError({ code: "LOCAL_PASSWORD_MISMATCH" });
      return;
    }
    setLoading(true);
    try {
      await sermsApi.resetPassword({ token, newPassword, confirmPassword });
      setNotice({ kind: "reset-complete" });
    } catch (requestError) {
      setError(requestError);
    } finally {
      setLoading(false);
    }
  }

  async function verifyUsername(event) {
    event.preventDefault();
    setLoading(true);
    setError(null);
    setRecoveredUsername("");
    try {
      const response = await sermsApi.confirmUsernameRecovery({ token });
      setRecoveredUsername(response.username);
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

  if (mode === "reset-password" && token) {
    return (
      <div className="auth-form-content animate-rise-in">
        <div className="auth-form-heading"><span className="auth-eyebrow"><KeyRound size={14} />SERMS</span><h2>{t("auth.recovery.resetTitle")}</h2></div>
        <form className="auth-form" onSubmit={submitPasswordReset} noValidate>
          {error && <p className="auth-alert is-error" role="alert"><CircleAlert size={17} />{recoveryErrorText}</p>}
          {notice?.kind === "reset-complete" && <p className="auth-alert is-success" role="status"><ShieldCheck size={17} />{t("auth.recovery.resetComplete")}</p>}
          {!notice && <>
            <PasswordField id="newPassword" label={t("auth.recovery.newPassword")} value={newPassword} onChange={(event) => setNewPassword(event.target.value)} autoComplete="new-password" hint={t("auth.register.passwordHint")} />
            <PasswordField id="confirmNewPassword" label={t("auth.recovery.confirmPassword")} value={confirmPassword} onChange={(event) => setConfirmPassword(event.target.value)} autoComplete="new-password" />
            <button className="auth-submit-button" type="submit" disabled={loading || !newPassword || !confirmPassword}>{t(loading ? "auth.recovery.resetting" : "auth.recovery.resetSubmit")}</button>
          </>}
          {notice?.kind === "reset-complete" && <button className="auth-submit-button" type="button" onClick={() => onNavigate("login")}>{t("auth.recovery.backToLogin")}</button>}
        </form>
      </div>
    );
  }

  if (mode === "verify-username" && token) {
    return (
      <div className="auth-form-content animate-rise-in">
        <div className="auth-form-heading"><span className="auth-eyebrow"><ShieldCheck size={14} />SERMS</span><h2>{t("auth.recovery.usernameTab")}</h2></div>
        <form className="auth-form" onSubmit={verifyUsername}>
          {error && <p className="auth-alert is-error" role="alert"><CircleAlert size={17} />{recoveryErrorText}</p>}
          {recoveredUsername && <p className="auth-alert is-success" role="status">{t("auth.recovery.usernameVerified").replace("{username}", recoveredUsername)}</p>}
          {!recoveredUsername && <button className="auth-submit-button" type="submit" disabled={loading}>{t(loading ? "auth.recovery.verifying" : "auth.recovery.verifyUsername")}</button>}
          {recoveredUsername && <button className="auth-submit-button" type="button" onClick={() => onNavigate("login")}>{t("auth.recovery.backToLogin")}</button>}
        </form>
      </div>
    );
  }

  return (
    <div className="auth-form-content animate-rise-in">
      <div className="auth-form-heading"><span className="auth-eyebrow"><KeyRound size={14} />SERMS</span><h2>{t("auth.recovery.title")}</h2><p>{t("auth.recovery.subtitle")}</p></div>
      <div className="auth-recovery-tabs" role="tablist" aria-label={t("auth.recovery.title")}>
        <button type="button" role="tab" aria-selected={tab === "password"} className={tab === "password" ? "is-active" : ""} onClick={() => { setTab("password"); setError(null); setNotice(null); }}>{t("auth.recovery.passwordTab")}</button>
        <button type="button" role="tab" aria-selected={tab === "username"} className={tab === "username" ? "is-active" : ""} onClick={() => { setTab("username"); setError(null); setNotice(null); }}>{t("auth.recovery.usernameTab")}</button>
      </div>
      <form className="auth-form" onSubmit={submitRecovery} noValidate>
        {error && <p className="auth-alert is-error" role="alert"><CircleAlert size={17} />{apiErrorText(error, t)}</p>}
        {tab === "password" ? <AuthTextField id="registeredUsername" label={t("auth.recovery.registeredUsername")} Icon={UserRound} value={registeredUsername} onChange={(event) => { setRegisteredUsername(event.target.value); setNotice(null); }} autoComplete="username" maxLength={40} />
          : <AuthTextField id="recoveryFullName" label={t("auth.recovery.fullName")} Icon={UserRound} value={fullName} onChange={(event) => { setFullName(event.target.value); setNotice(null); }} autoComplete="name" maxLength={100} />}
        <AuthTextField id="recoveryContact" label={t("auth.recovery.registeredContact")} Icon={Mail} value={contact} onChange={(event) => { setContact(event.target.value); setNotice(null); }} autoComplete="email" maxLength={254} />
        {notice && <p className={`auth-alert ${notice.kind === "delivery-unavailable" ? "is-warning" : "is-success"}`} role="status">{t(notice.kind === "delivery-unavailable" ? "auth.recovery.deliveryUnavailable" : "auth.recovery.genericNotice")}</p>}
        <button className="auth-submit-button" type="submit" disabled={loading || !contact || (tab === "password" ? !registeredUsername : !fullName)}>
          <span>{t(loading ? "auth.recovery.submitting" : tab === "password" ? "auth.recovery.requestPassword" : "auth.recovery.requestUsername")}</span>
          {!loading && <Mail size={17} />}
        </button>
      </form>
    </div>
  );
}

export default RecoveryForm;
