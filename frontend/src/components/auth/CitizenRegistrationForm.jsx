import { useState } from "react";
import { ArrowRight, CircleAlert, Mail, Phone, UserRound } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import AuthTextField from "./AuthTextField.jsx";
import PasswordField from "./PasswordField.jsx";
import { apiErrorText } from "./authFormUtils.js";

const initialValues = { fullName: "", username: "", email: "", mobileNumber: "", password: "", confirmPassword: "" };
const usernamePattern = /^[A-Za-z0-9._-]{3,40}$/;
const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const mobilePattern = /^(?:\+?8801[3-9][0-9]{8}|01[3-9][0-9]{8})$/;
const passwordPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}$/;

function CitizenRegistrationForm({ onAuthenticated, onNavigate }) {
  const { t } = usePreferences();
  const [values, setValues] = useState(initialValues);
  const [fieldErrors, setFieldErrors] = useState({});
  const [serverError, setServerError] = useState(null);
  const [loading, setLoading] = useState(false);

  function update(field) {
    return (event) => {
      setValues((current) => ({ ...current, [field]: event.target.value }));
      setFieldErrors((current) => ({ ...current, [field]: "" }));
      setServerError(null);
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

  async function handleSubmit(event) {
    event.preventDefault();
    setServerError(null);
    const errors = validate();
    setFieldErrors(errors);
    if (Object.keys(errors).length) return;

    setLoading(true);
    try {
      const session = await sermsApi.registerCitizen({
        ...values,
        fullName: values.fullName.trim(),
        username: values.username.trim(),
        email: values.email.trim(),
        mobileNumber: values.mobileNumber.replace(/[\s-]/g, ""),
      });
      onAuthenticated(session);
    } catch (error) {
      setServerError(error);
      const serverFields = error.fieldErrors || {};
      if (serverFields.passwordConfirmationValid) serverFields.confirmPassword = t("auth.register.passwordMismatch");
      setFieldErrors((current) => ({ ...current, ...serverFields }));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-form-content animate-rise-in">
      <div className="auth-form-heading">
        <span className="auth-eyebrow">{t("auth.login.roles.CITIZEN")}</span>
        <h2>{t("auth.register.title")}</h2>
        <p>{t("auth.register.subtitle")}</p>
      </div>
      <form className="auth-form auth-register-form" onSubmit={handleSubmit} noValidate>
        {serverError && <p className="auth-alert is-error" role="alert"><CircleAlert size={17} />{apiErrorText(serverError, t)}</p>}
        <AuthTextField id="fullName" label={t("auth.register.fullName")} Icon={UserRound} value={values.fullName} onChange={update("fullName")} autoComplete="name" maxLength={100} error={fieldErrors.fullName} />
        <AuthTextField id="username" label={t("auth.register.username")} Icon={UserRound} value={values.username} onChange={update("username")} autoComplete="username" maxLength={40} hint={t("auth.register.usernameHint")} error={fieldErrors.username} />
        <AuthTextField id="email" label={t("auth.register.email")} Icon={Mail} type="email" value={values.email} onChange={update("email")} autoComplete="email" inputMode="email" maxLength={254} error={fieldErrors.email} />
        <AuthTextField id="mobileNumber" label={t("auth.register.mobile")} Icon={Phone} type="tel" value={values.mobileNumber} onChange={update("mobileNumber")} autoComplete="tel" inputMode="tel" maxLength={20} hint={t("auth.register.mobileHint")} error={fieldErrors.mobileNumber} />
        <PasswordField id="registerPassword" name="password" label={t("auth.register.password")} value={values.password} onChange={update("password")} autoComplete="new-password" hint={t("auth.register.passwordHint")} error={fieldErrors.password} />
        <PasswordField id="confirmPassword" name="confirmPassword" label={t("auth.register.confirmPassword")} value={values.confirmPassword} onChange={update("confirmPassword")} autoComplete="new-password" error={fieldErrors.confirmPassword} />
        <p className="auth-inline-note">{t("auth.register.citizenOnly")}</p>
        <button type="submit" className="auth-submit-button" disabled={loading || !values.fullName || !values.username || !values.email || !values.mobileNumber || !values.password || !values.confirmPassword}>
          <span>{t(loading ? "auth.register.submitting" : "auth.register.submit")}</span>
          {!loading && <ArrowRight size={17} />}
        </button>
      </form>
      <p className="auth-switch-prompt">{t("auth.register.haveAccount")} <button type="button" onClick={() => onNavigate("login")}>{t("auth.register.loginLink")}</button></p>
    </div>
  );
}

export default CitizenRegistrationForm;
