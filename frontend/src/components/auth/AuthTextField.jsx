import { usePreferences } from "../../contexts/PreferencesContext.jsx";

function AuthTextField({ id, label, Icon, type = "text", value, onChange, autoComplete, error, hint, required = true, inputMode, maxLength, pattern, title }) {
  const { language } = usePreferences();
  return (
    <div className="auth-field">
      <label htmlFor={id}>{label}</label>
      <div className={`auth-input-wrap${error ? " has-error" : ""}`}>
        {Icon && <Icon className="auth-field-icon" size={17} aria-hidden="true" />}
        <input
          id={id}
          name={id}
          type={type}
          value={value}
          onChange={onChange}
          autoComplete={autoComplete}
          required={required}
          inputMode={inputMode}
          maxLength={maxLength}
          pattern={pattern}
          title={title}
          lang={language}
          aria-invalid={Boolean(error)}
          aria-describedby={error ? `${id}-error` : hint ? `${id}-hint` : undefined}
        />
      </div>
      {hint && <p className="auth-field-hint" id={`${id}-hint`}>{hint}</p>}
      {error && <p className="auth-field-error" id={`${id}-error`}>{error}</p>}
    </div>
  );
}

export default AuthTextField;
