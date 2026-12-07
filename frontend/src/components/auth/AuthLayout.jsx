import { ArrowLeft, ShieldCheck } from "lucide-react";
import LanguageSwitcher from "../LanguageSwitcher.jsx";
import ThemeToggle from "../ThemeToggle.jsx";
import { usePreferences } from "../../contexts/PreferencesContext.jsx";

function AuthLayout({ children, onBackToLogin }) {
  const { t } = usePreferences();

  return (
    <main className="auth-page">
      <header className="auth-topbar">
        <a className="auth-brand" href="/" aria-label={t("nav.homeLogo")}>
          <ShieldCheck size={22} strokeWidth={2.1} />
          <span>SERMS</span>
        </a>
        <div className="auth-topbar-controls">
          {onBackToLogin && <button className="auth-back-link" type="button" onClick={onBackToLogin}><ArrowLeft size={15} />{t("auth.recovery.backToLogin")}</button>}
          <LanguageSwitcher />
          <ThemeToggle />
        </div>
      </header>
      <div className="auth-content">
        <aside className="auth-aside" aria-label={t("auth.brandTagline")}>
          <div className="auth-aside-mark"><ShieldCheck size={31} strokeWidth={1.7} /></div>
          <p className="auth-aside-kicker">SERMS</p>
          <h1>{t("auth.brandTagline")}</h1>
          <p className="auth-aside-copy">{t("app.description")}</p>
          <span className="auth-aside-accent" />
        </aside>
        <section className="auth-form-panel">
          {children}
        </section>
      </div>
      <footer className="auth-footer"><span>{t("app.title")}</span><span>© {new Date().getFullYear()} SERMS</span></footer>
    </main>
  );
}

export default AuthLayout;
