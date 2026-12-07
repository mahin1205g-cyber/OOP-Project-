import { useEffect, useState } from "react";
import { ArrowRight, CircleAlert, CheckCircle2, Mail, MapPin, Phone, UserRound, Users } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import AuthTextField from "./AuthTextField.jsx";
import PasswordField from "./PasswordField.jsx";
import { apiErrorText } from "./authFormUtils.js";

const initialValues = {
  teamId: "", fullName: "", username: "", email: "", mobileNumber: "", password: "", confirmPassword: "",
  reason: "", proposedTeamName: "", district: "", teamDescription: "", leaderInformation: "",
};
const usernamePattern = /^[A-Za-z0-9._-]{3,40}$/;
const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const mobilePattern = /^(?:\+?8801[3-9][0-9]{8}|01[3-9][0-9]{8})$/;
const passwordPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}$/;

function ApplicationForm({ mode, onNavigate }) {
  const { t } = usePreferences();
  const [values, setValues] = useState(initialValues);
  const [teams, setTeams] = useState([]);
  const [teamsLoading, setTeamsLoading] = useState(mode === "team-join-application");
  const [teamsFailed, setTeamsFailed] = useState(false);
  const [fieldErrors, setFieldErrors] = useState({});
  const [requestError, setRequestError] = useState(null);
  const [loading, setLoading] = useState(false);
  const [submitted, setSubmitted] = useState(false);
  const prefix = mode === "rescue-team-application" ? "rescueTeam" : "teamJoin";
  const title = t(`auth.applications.${prefix}Title`);

  async function loadTeams() {
    setTeamsLoading(true);
    setTeamsFailed(false);
    try {
      const list = await sermsApi.get("/api/auth/applications/teams");
      setTeams(list);
      setTeamsFailed(false);
    } catch {
      setTeamsFailed(true);
    } finally {
      setTeamsLoading(false);
    }
  }

  useEffect(() => {
    if (mode === "team-join-application") loadTeams();
  }, [mode]);

  function update(field) {
    return (event) => {
      const value = event.target.value;
      setValues((current) => ({ ...current, [field]: value }));
      setFieldErrors((current) => ({ ...current, [field]: "" }));
      setRequestError(null);
    };
  }

  function validate() {
    const errors = {};
    if (!values.fullName.trim() || values.fullName.trim().length > 100) errors.fullName = t("auth.applications.invalidFullName");
    if (!usernamePattern.test(values.username.trim())) errors.username = t("auth.register.usernameHint");
    if (!emailPattern.test(values.email.trim())) errors.email = t("auth.applications.invalidEmail");
    if (!mobilePattern.test(values.mobileNumber.replace(/[\s-]/g, ""))) errors.mobileNumber = t("auth.register.invalidMobile");
    if (!passwordPattern.test(values.password)) errors.password = t("auth.register.weakPassword");
    if (values.password !== values.confirmPassword) errors.confirmPassword = t("auth.register.passwordMismatch");
    if (values.reason.trim().length < 10 || values.reason.trim().length > 2000) errors.reason = t("auth.applications.invalidReason");
    if (mode === "team-join-application" && !values.teamId) errors.teamId = t("auth.applications.chooseTeam");
    if (mode === "rescue-team-application") {
      if (values.proposedTeamName.trim().length < 3 || values.proposedTeamName.trim().length > 100) errors.proposedTeamName = t("auth.applications.invalidTeamName");
      if (!values.district.trim() || values.district.trim().length > 100) errors.district = t("auth.applications.invalidDistrict");
      if (values.teamDescription.trim().length < 10 || values.teamDescription.trim().length > 2000) errors.teamDescription = t("auth.applications.invalidTeamDescription");
      if (values.leaderInformation.trim().length < 3 || values.leaderInformation.trim().length > 1000) errors.leaderInformation = t("auth.applications.invalidLeaderInformation");
    }
    return errors;
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setRequestError(null);
    const errors = validate();
    setFieldErrors(errors);
    if (Object.keys(errors).length) return;
    const endpoint = mode === "rescue-team-application" ? "rescue-team" : "team-join";
    const payload = {
      fullName: values.fullName.trim(),
      username: values.username.trim(),
      email: values.email.trim(),
      mobileNumber: values.mobileNumber.replace(/[\s-]/g, ""),
      password: values.password,
      confirmPassword: values.confirmPassword,
      reason: values.reason.trim(),
    };
    if (mode === "rescue-team-application") Object.assign(payload, {
      proposedTeamName: values.proposedTeamName.trim(),
      district: values.district.trim(),
      teamDescription: values.teamDescription.trim(),
      leaderInformation: values.leaderInformation.trim(),
    });
    if (mode === "team-join-application") payload.teamId = Number(values.teamId);
    setLoading(true);
    try {
      await sermsApi.post(`/api/auth/applications/${endpoint}`, payload);
      setSubmitted(true);
    } catch (error) {
      setRequestError(error);
      setFieldErrors((current) => ({ ...current, ...(error.fieldErrors || {}) }));
    } finally {
      setLoading(false);
    }
  }

  if (submitted) {
    return (
      <div className="auth-form-content animate-rise-in">
        <div className="auth-form-heading">
          <span className="auth-eyebrow"><CheckCircle2 size={14} />{t("auth.applications.submittedLabel")}</span>
          <h2>{t("auth.applications.submittedTitle")}</h2>
          <p>{t("auth.applications.submittedNotice")}</p>
        </div>
        <button className="auth-submit-button" type="button" onClick={() => onNavigate("login")}>{t("auth.recovery.backToLogin")} <ArrowRight size={16} /></button>
      </div>
    );
  }

  return (
    <div className="auth-form-content animate-rise-in">
      <div className="auth-form-heading">
        <span className="auth-eyebrow"><Users size={14} />{t("auth.applications.pendingReview")}</span>
        <h2>{title}</h2>
        <p>{t(`auth.applications.${prefix}Subtitle`)}</p>
      </div>
      <form className="auth-form auth-register-form" onSubmit={handleSubmit} noValidate>
        {requestError && <p className="auth-alert is-error" role="alert"><CircleAlert size={17} />{apiErrorText(requestError, t)}</p>}
        {mode === "team-join-application" && <div className="auth-field">
          <label htmlFor="applicationTeam">{t("auth.applications.teamSelect")}</label>
          <div className="auth-input-wrap"><MapPin className="auth-field-icon" size={17} aria-hidden="true" />
            <select id="applicationTeam" value={values.teamId} onChange={update("teamId")} required aria-invalid={Boolean(fieldErrors.teamId)}>
              <option value="">{t("auth.applications.chooseTeam")}</option>
              {teams.map((team) => <option key={team.id} value={team.id}>{team.name} — {team.district} ({team.activeMembers}/{team.memberLimit})</option>)}
            </select>
          </div>
          {fieldErrors.teamId && <p className="auth-field-error" role="alert">{fieldErrors.teamId}</p>}
          {teamsLoading && <p className="auth-field-hint">{t("auth.applications.loadingTeams")}</p>}
          {teamsFailed && <p className="auth-field-error" role="alert">{t("auth.applications.teamsFailed")} <button type="button" onClick={loadTeams}>{t("workspace.retry")}</button></p>}
          {!teamsLoading && !teamsFailed && teams.length === 0 && <p className="auth-field-hint">{t("auth.applications.noOpenTeams")}</p>}
        </div>}
        <AuthTextField id="applicationFullName" label={t("auth.register.fullName")} Icon={UserRound} value={values.fullName} onChange={update("fullName")} autoComplete="name" maxLength={100} error={fieldErrors.fullName} />
        <AuthTextField id="applicationUsername" label={t("auth.register.username")} Icon={UserRound} value={values.username} onChange={update("username")} autoComplete="username" maxLength={40} hint={t("auth.register.usernameHint")} error={fieldErrors.username} />
        <AuthTextField id="applicationEmail" label={t("auth.register.email")} Icon={Mail} type="email" value={values.email} onChange={update("email")} autoComplete="email" inputMode="email" maxLength={254} error={fieldErrors.email} />
        <AuthTextField id="applicationMobile" label={t("auth.register.mobile")} Icon={Phone} type="tel" value={values.mobileNumber} onChange={update("mobileNumber")} autoComplete="tel" inputMode="tel" maxLength={20} hint={t("auth.register.mobileHint")} error={fieldErrors.mobileNumber} />
        <p className="auth-field-hint">{t("auth.applications.identityCheck")}</p>
        {mode === "rescue-team-application" && <>
          <AuthTextField id="proposedTeamName" label={t("auth.applications.teamName")} Icon={Users} value={values.proposedTeamName} onChange={update("proposedTeamName")} maxLength={100} error={fieldErrors.proposedTeamName} />
          <AuthTextField id="teamDistrict" label={t("auth.applications.district")} Icon={MapPin} value={values.district} onChange={update("district")} maxLength={100} error={fieldErrors.district} />
          <TextAreaField id="teamDescription" label={t("auth.applications.teamDescription")} value={values.teamDescription} onChange={update("teamDescription")} error={fieldErrors.teamDescription} />
          <TextAreaField id="leaderInformation" label={t("auth.applications.leaderInformation")} value={values.leaderInformation} onChange={update("leaderInformation")} hint={t("auth.applications.leaderApplicantHint")} error={fieldErrors.leaderInformation} />
        </>}
        <PasswordField id="applicationPassword" name="password" label={t("auth.register.password")} value={values.password} onChange={update("password")} autoComplete="new-password" hint={t("auth.register.passwordHint")} error={fieldErrors.password} />
        <PasswordField id="applicationConfirmPassword" name="confirmPassword" label={t("auth.register.confirmPassword")} value={values.confirmPassword} onChange={update("confirmPassword")} autoComplete="new-password" error={fieldErrors.confirmPassword} />
        <TextAreaField id="applicationReason" label={t("auth.applications.reason")} value={values.reason} onChange={update("reason")} error={fieldErrors.reason} />
        <p className="auth-inline-note">{t("auth.applications.pendingNotice")}</p>
        <button type="submit" className="auth-submit-button" disabled={loading || (mode === "team-join-application" && (!values.teamId || teamsLoading || teamsFailed))}>
          <span>{t(loading ? "auth.applications.submitting" : "auth.applications.submit")}</span>{!loading && <ArrowRight size={17} />}
        </button>
      </form>
      <p className="auth-switch-prompt">{t("auth.register.haveAccount")} <button type="button" onClick={() => onNavigate("login")}>{t("auth.register.loginLink")}</button></p>
    </div>
  );
}

function TextAreaField({ id, label, value, onChange, hint, error }) {
  return <div className="auth-field auth-app-textarea-field">
    <label htmlFor={id}>{label}</label>
    <textarea id={id} value={value} onChange={onChange} required maxLength={2000} aria-invalid={Boolean(error)} aria-describedby={error ? `${id}-error` : hint ? `${id}-hint` : undefined} />
    {hint && <p className="auth-field-hint" id={`${id}-hint`}>{hint}</p>}
    {error && <p className="auth-field-error" id={`${id}-error`}>{error}</p>}
  </div>;
}

export default ApplicationForm;
