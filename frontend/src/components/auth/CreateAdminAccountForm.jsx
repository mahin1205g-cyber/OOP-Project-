import { useCallback, useEffect, useState } from "react";
import { ArrowRight, CircleAlert, Mail, Phone, ShieldCheck, UserRound, CheckCircle2 } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import AuthTextField from "./AuthTextField.jsx";
import PasswordField from "./PasswordField.jsx";
import { apiErrorText } from "./authFormUtils.js";

const emptyValues = { fullName: "", username: "", email: "", mobileNumber: "", password: "", confirmPassword: "" };
const usernamePattern = /^[A-Za-z0-9._-]{3,40}$/;
const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const mobilePattern = /^(?:\+?8801[3-9][0-9]{8}|01[3-9][0-9]{8})$/;
const passwordPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}$/;

function CreateAdminAccountForm({ onNavigate }) {
  const { t } = usePreferences();
  const [values, setValues] = useState(emptyValues);
  const [fieldErrors, setFieldErrors] = useState({});
  const [setupState, setSetupState] = useState("checking");
  const [requestError, setRequestError] = useState(null);
  const [saving, setSaving] = useState(false);

  const checkSetup = useCallback(async () => {
    setSetupState("checking");
    try {
      const status = await sermsApi.getAdminSetupStatus();
      setSetupState(status.available ? "available" : "closed");
    } catch {
      setSetupState("unavailable");
    }
  }, []);

  useEffect(() => { checkSetup(); }, [checkSetup]);

  function update(field) {
    return (event) => {
      setValues((current) => ({ ...current, [field]: event.target.value }));
      setFieldErrors((current) => ({ ...current, [field]: "" }));
      setRequestError(null);
    };
  }

  function validate() {
    const errors = {};
    if (!values.fullName.trim() || values.fullName.trim().length > 100) errors.fullName = t("auth.register.invalidFullName");
    if (!usernamePattern.test(values.username.trim())) errors.username = t("auth.register.usernameHint");
    if (!emailPattern.test(values.email.trim())) errors.email = t("auth.register.invalidEmail");
    if (!mobilePattern.test(values.mobileNumber.replace(/[\s-]/g, ""))) errors.mobileNumber = t("auth.register.invalidMobile");
    if (!passwordPattern.test(values.password)) errors.password = t("auth.register.weakPassword");
    if (values.password !== values.confirmPassword) errors.confirmPassword = t("auth.register.passwordMismatch");
    return errors;
  }

  async function submit(event) {
    event.preventDefault();
    setRequestError(null);
    const errors = validate();
    setFieldErrors(errors);
    if (Object.keys(errors).length) return;

    setSaving(true);
    try {
      await sermsApi.createFirstAdmin({
        ...values,
        fullName: values.fullName.trim(),
        username: values.username.trim(),
        email: values.email.trim(),
        mobileNumber: values.mobileNumber.replace(/[\s-]/g, ""),
      });
      onNavigate("login", { adminCreated: true });
    } catch (error) {
      setRequestError(error);
      if (error.code === "ADMIN_SETUP_CLOSED") setSetupState("closed");
      const serverFields = { ...(error.fieldErrors || {}) };
      if (serverFields.passwordConfirmationValid) serverFields.confirmPassword = t("auth.register.passwordMismatch");
      setFieldErrors((current) => ({ ...current, ...serverFields }));
    } finally {
      setSaving(false);
    }
  }

  if (setupState === "checking") return <div className="auth-form-content animate-rise-in"><p className="auth-field-hint" role="status">{t("auth.createAdmin.checking")}</p></div>;
  if (setupState === "closed") return <div className="auth-form-content animate-rise-in">
    <div className="auth-form-heading"><span className="auth-eyebrow"><ShieldCheck size={14} />SERMS</span><h2>{t("auth.createAdmin.closedTitle")}</h2><p>{t("auth.createAdmin.closedNotice")}</p></div>
    <button className="auth-submit-button" type="button" onClick={() => onNavigate("login")}>{t("auth.recovery.backToLogin")} <ArrowRight size={16} /></button>
  </div>;
  if (setupState === "unavailable") return <div className="auth-form-content animate-rise-in">
    <p className="auth-alert is-error" role="alert"><CircleAlert size={17} />{t("auth.createAdmin.statusUnavailable")}</p>
    <button className="auth-submit-button" type="button" onClick={checkSetup}>{t("workspace.retry")}</button>
  </div>;

  return <div className="auth-form-content animate-rise-in">
    <div className="auth-form-heading">
      <span className="auth-eyebrow"><ShieldCheck size={14} />{t("auth.createAdmin.firstAdmin")}</span>
      <h2>{t("auth.createAdmin.title")}</h2>
      <p>{t("auth.createAdmin.subtitle")}</p>
    </div>
    <form className="auth-form auth-register-form" onSubmit={submit} noValidate>
      {requestError && <p className="auth-alert is-error" role="alert"><CircleAlert size={17} />{apiErrorText(requestError, t)}</p>}
      <AuthTextField id="firstAdminFullName" label={t("auth.register.fullName")} Icon={UserRound} value={values.fullName} onChange={update("fullName")} autoComplete="name" maxLength={100} error={fieldErrors.fullName} />
      <AuthTextField id="firstAdminUsername" label={t("auth.register.username")} Icon={UserRound} value={values.username} onChange={update("username")} autoComplete="username" maxLength={40} hint={t("auth.register.usernameHint")} error={fieldErrors.username} />
      <AuthTextField id="firstAdminEmail" label={t("auth.register.email")} Icon={Mail} type="email" value={values.email} onChange={update("email")} autoComplete="email" inputMode="email" maxLength={254} error={fieldErrors.email} />
      <AuthTextField id="firstAdminMobile" label={t("auth.register.mobile")} Icon={Phone} type="tel" value={values.mobileNumber} onChange={update("mobileNumber")} autoComplete="tel" inputMode="tel" maxLength={20} hint={t("auth.register.mobileHint")} error={fieldErrors.mobileNumber} />
      <PasswordField id="firstAdminPassword" name="password" label={t("auth.register.password")} value={values.password} onChange={update("password")} autoComplete="new-password" hint={t("auth.register.passwordHint")} error={fieldErrors.password} />
      <PasswordField id="firstAdminConfirmPassword" name="confirmPassword" label={t("auth.register.confirmPassword")} value={values.confirmPassword} onChange={update("confirmPassword")} autoComplete="new-password" error={fieldErrors.confirmPassword} />
      <p className="auth-inline-note">{t("auth.createAdmin.roleNote")}</p>
      <button type="submit" className="auth-submit-button" disabled={saving || Object.values(values).some((value) => !value.trim())}>
        <span>{t(saving ? "auth.createAdmin.submitting" : "auth.createAdmin.submit")}</span>{!saving && <ArrowRight size={17} />}
      </button>
    </form>
  </div>;
}

export default CreateAdminAccountForm;
