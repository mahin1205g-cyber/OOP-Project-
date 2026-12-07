import { useCallback, useEffect, useState } from "react";
import { AlertCircle, CheckCircle2, Mail, Phone, ShieldCheck, UserRound } from "lucide-react";
import { sermsApi } from "../../api/sermsApi.js";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";
import AuthTextField from "../auth/AuthTextField.jsx";
import PasswordField from "../auth/PasswordField.jsx";
import { workspaceErrorText } from "./workspaceErrorText.js";

const emptyDraft = { fullName: "", username: "", email: "", mobileNumber: "", password: "", confirmPassword: "" };

function AdminAccountManagement({ session }) {
  const { t } = usePreferences();
  const [accounts, setAccounts] = useState([]);
  const [draft, setDraft] = useState(emptyDraft);
  const [loading, setLoading] = useState(true);
  const [failed, setFailed] = useState(false);
  const [saving, setSaving] = useState(false);
  const [notice, setNotice] = useState(null);
  const [confirmError, setConfirmError] = useState("");

  const load = useCallback(async () => {
    setLoading(true);
    setFailed(false);
    try {
      setAccounts(await sermsApi.getAdminAccounts(session.accessToken));
    } catch {
      setFailed(true);
    } finally {
      setLoading(false);
    }
  }, [session.accessToken]);

  useEffect(() => { load(); }, [load]);

  function update(field) {
    return (event) => {
      setDraft((current) => ({ ...current, [field]: event.target.value }));
      if (field === "password" || field === "confirmPassword") setConfirmError("");
      setNotice(null);
    };
  }

  async function create(event) {
    event.preventDefault();
    setNotice(null);
    if (draft.password !== draft.confirmPassword) {
      setConfirmError(t("auth.register.passwordMismatch"));
      return;
    }
    setSaving(true);
    try {
      await sermsApi.createAdminAccount({
        ...draft,
        fullName: draft.fullName.trim(),
        username: draft.username.trim(),
        email: draft.email.trim(),
        mobileNumber: draft.mobileNumber.replace(/[\s-]/g, ""),
      }, session.accessToken);
      setDraft(emptyDraft);
      setNotice({ success: true, text: t("workspace.applications.adminCreated") });
      await load();
    } catch (error) {
      if (error.fieldErrors?.passwordConfirmationValid) setConfirmError(t("auth.register.passwordMismatch"));
      setNotice({ success: false, text: workspaceErrorText(error, t, "applications.actionFailed") });
    } finally {
      setSaving(false);
    }
  }

  return <section className="workspace-panel animate-rise-in application-review-panel">
    <header className="workspace-panel-heading">
      <span className="auth-eyebrow"><ShieldCheck size={14} />{t("auth.login.roles.ADMIN")}</span>
      <h1>{t("workspace.applications.adminManagementTitle")}</h1>
      <p>{t("workspace.applications.adminManagementDescription")}</p>
    </header>
    {notice && <p className={`auth-alert ${notice.success ? "is-success" : "is-error"}`} role={notice.success ? "status" : "alert"}>{notice.success ? <CheckCircle2 size={16} /> : <AlertCircle size={16} />}{notice.text}</p>}
    <form className="team-member-form admin-create-form" onSubmit={create}>
      <h2>{t("workspace.applications.createAdmin")}</h2>
      <div className="team-member-fields">
        <AuthTextField id="adminFullName" label={t("auth.register.fullName")} Icon={UserRound} value={draft.fullName} onChange={update("fullName")} autoComplete="name" maxLength={100} />
        <AuthTextField id="adminUsername" label={t("auth.register.username")} Icon={UserRound} value={draft.username} onChange={update("username")} autoComplete="username" maxLength={40} hint={t("auth.register.usernameHint")} />
        <AuthTextField id="adminEmail" label={t("auth.register.email")} Icon={Mail} type="email" value={draft.email} onChange={update("email")} autoComplete="email" maxLength={254} />
        <AuthTextField id="adminMobile" label={t("auth.register.mobile")} Icon={Phone} type="tel" value={draft.mobileNumber} onChange={update("mobileNumber")} autoComplete="tel" maxLength={20} hint={t("auth.register.mobileHint")} />
        <PasswordField id="adminPassword" name="password" label={t("auth.register.password")} value={draft.password} onChange={update("password")} autoComplete="new-password" hint={t("auth.register.passwordHint")} />
        <PasswordField id="adminConfirmPassword" name="confirmPassword" label={t("auth.register.confirmPassword")} value={draft.confirmPassword} onChange={update("confirmPassword")} autoComplete="new-password" error={confirmError} />
        <button className="workspace-primary-action" type="submit" disabled={saving || Object.values(draft).some((value) => !value.trim())}>{t(saving ? "auth.createAdmin.submitting" : "workspace.applications.createAdmin")}</button>
      </div>
    </form>
    {loading && <p className="dashboard-inline-state" role="status">{t("workspace.loading")}</p>}
    {failed && <div className="dashboard-inline-error" role="alert"><AlertCircle size={17} />{t("workspace.loadError")}<button type="button" onClick={load}>{t("workspace.retry")}</button></div>}
    {!loading && !failed && <>
      <h2 className="admin-account-list-title">{t("workspace.applications.adminListTitle")}</h2>
      <ul className="application-review-list">{accounts.map((account) => <li className="application-review-card admin-account-card" key={account.id}>
        <div className="admin-account-identity"><div><span className="workspace-report-id">#{account.id} · {t(`auth.login.roles.${account.role}`)}</span><h2>{account.fullName}</h2><span>@{account.username} · {account.email} · {account.mobileNumber}</span></div></div>
      </li>)}</ul>
    </>}
  </section>;
}

export default AdminAccountManagement;
