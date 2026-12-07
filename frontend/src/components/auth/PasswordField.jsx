import { Eye, EyeOff, LockKeyhole } from "lucide-react";
import { useState } from "react";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";

function PasswordField({ id, label, name = id, value, onChange, autoComplete, error, hint, required = true }) {
  const { t } = usePreferences();
  const [visible, setVisible] = useState(false);

  return (
    <div className="auth-field">
      <label htmlFor={id}>{label}</label>
      <div className={`auth-input-wrap${error ? " has-error" : ""}`}>
        <LockKeyhole className="auth-field-icon" size={17} aria-hidden="true" />
        <input
          id={id}
          name={name}
          type={visible ? "text" : "password"}
          value={value}
          onChange={onChange}
          autoComplete={autoComplete}
          required={required}
          minLength={10}
          maxLength={72}
          aria-invalid={Boolean(error)}
          aria-describedby={error ? `${id}-error` : hint ? `${id}-hint` : undefined}
        />
        <button className="auth-password-toggle" type="button" onClick={() => setVisible((current) => !current)} aria-label={t(visible ? "auth.login.hidePassword" : "auth.login.showPassword")}>
          {visible ? <EyeOff size={17} /> : <Eye size={17} />}
        </button>
      </div>
      {hint && <p className="auth-field-hint" id={`${id}-hint`}>{hint}</p>}
      {error && <p className="auth-field-error" id={`${id}-error`}>{error}</p>}
    </div>
  );
}

export default PasswordField;
