import Icon from "./Icon.jsx";
import { usePreferences } from "../contexts/PreferencesContext.jsx";

function Footer() {
  const { t } = usePreferences();
  return (
    <footer className="bg-surface-50">
      <div className="mx-auto max-w-7xl px-5 pb-6 pt-14 sm:px-8 lg:px-10">
        <div className="grid gap-10 border-b border-slate-200 pb-10 md:grid-cols-[1.5fr_0.8fr_1fr]">
          <div className="max-w-sm">
            <a href="#home" className="inline-flex items-center gap-3" aria-label={t("nav.homeLogo")}>
              <span className="flex h-11 w-11 items-center justify-center rounded-2xl bg-navy-950 text-white"><Icon name="shield" size={24} /></span>
              <span className="text-sm font-extrabold tracking-[0.08em] text-navy-950">SERMS</span>
            </a>
            <p className="mt-4 text-sm leading-7 text-ink-muted">{t("footer.brandDescription")}</p>
          </div>
          <div>
            <h2 className="text-sm font-bold text-navy-950">{t("footer.explore")}</h2>
            <div className="mt-4 flex flex-col items-start gap-3 text-sm text-ink-muted">
              <a className="transition hover:text-emergency-700" href="#home">{t("nav.home")}</a>
              <a className="transition hover:text-emergency-700" href="#about">{t("nav.about")}</a>
              <a className="transition hover:text-emergency-700" href="#services">{t("nav.services")}</a>
              <a id="login" className="transition hover:text-emergency-700" href="#login" aria-label={t("footer.loginLabel")}>{t("nav.login")}</a>
            </div>
          </div>
          <div>
            <h2 className="text-sm font-bold text-navy-950">{t("footer.projectNoteTitle")}</h2>
            <p className="mt-4 text-sm leading-7 text-ink-muted">{t("footer.projectNote")}</p>
          </div>
        </div>
        <div className="flex flex-col gap-2 pt-5 text-xs text-ink-muted sm:flex-row sm:items-center sm:justify-between">
          <p>{t("footer.copyright").replace("{year}", String(new Date().getFullYear()))}</p>
          <p className="font-medium">{t("footer.emergencyNotice")}</p>
        </div>
      </div>
    </footer>
  );
}

export default Footer;
