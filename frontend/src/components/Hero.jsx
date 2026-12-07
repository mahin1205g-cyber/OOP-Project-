import Icon from "./Icon.jsx";
import { usePreferences } from "../contexts/PreferencesContext.jsx";

function JourneyCard() {
  const { t } = usePreferences();
  const steps = [t("hero.stepReport"), t("hero.stepReview"), t("hero.stepRespond")];
  return (
    <div className="relative mx-auto w-full max-w-[520px] animate-rise-in-delayed">
      <div className="absolute -right-4 top-5 h-32 w-32 rounded-full bg-emergency-100/70 blur-2xl sm:-right-8" />
      <div className="absolute -bottom-7 left-5 h-32 w-32 rounded-full bg-blue-100/70 blur-2xl" />
      <div className="relative overflow-hidden rounded-[30px] border border-slate-200 bg-white p-5 shadow-[0_28px_70px_-38px_rgba(11,29,53,0.35)] sm:p-7">
        <div className="flex items-center justify-between gap-4">
          <div>
            <p className="text-xs font-bold uppercase tracking-[0.16em] text-ink-muted">{t("hero.journeyEyebrow")}</p>
            <h2 className="mt-2 text-xl font-bold tracking-tight text-navy-950 sm:text-2xl">{t("hero.journeyTitle")}</h2>
          </div>
          <span className="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-emergency-50 text-emergency-700"><Icon name="location" size={24} /></span>
        </div>
        <div className="relative mt-8 rounded-2xl bg-surface-50 px-4 py-6 sm:px-6">
          <div className="absolute left-[16%] right-[16%] top-[39px] h-px bg-slate-200" />
          <div className="relative grid grid-cols-3 gap-2">
            {steps.map((step, index) => <div key={step} className="flex flex-col items-center text-center">
              <span className={`flex h-9 w-9 items-center justify-center rounded-full border-4 border-white ${index === 0 ? "bg-emergency-600 text-white" : "bg-navy-100 text-navy-700"}`}>
                {index === 0 ? <Icon name="check" size={16} strokeWidth={2.4} /> : <span className="text-xs font-bold">0{index + 1}</span>}
              </span>
              <span className="mt-3 text-xs font-bold text-navy-900 sm:text-sm">{step}</span>
            </div>)}
          </div>
        </div>
        <div className="mt-5 flex items-start gap-3 rounded-2xl border border-slate-100 bg-white px-4 py-4">
          <span className="mt-0.5 flex h-8 w-8 shrink-0 items-center justify-center rounded-xl bg-navy-50 text-navy-700"><Icon name="clock" size={17} /></span>
          <p className="text-sm leading-6 text-ink-muted">{t("hero.journeyNote")}</p>
        </div>
      </div>
      <div className="absolute -left-5 bottom-16 hidden animate-float items-center gap-3 rounded-2xl border border-slate-200 bg-white px-4 py-3 shadow-lg shadow-navy-950/5 sm:flex">
        <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-emergency-50 text-emergency-700"><Icon name="shield" size={19} /></span>
        <span><span className="block text-xs font-bold text-navy-950">{t("hero.peopleTitle")}</span><span className="mt-0.5 block text-[11px] text-ink-muted">{t("hero.peopleCaption")}</span></span>
      </div>
    </div>
  );
}

function Hero() {
  const { t } = usePreferences();
  return (
    <section id="home" className="theme-page-surface relative isolate overflow-hidden">
      <div className="pointer-events-none absolute -right-40 top-10 -z-10 h-[460px] w-[460px] rounded-full border border-slate-100 sm:right-[-130px] sm:h-[620px] sm:w-[620px]" />
      <div className="pointer-events-none absolute -right-24 top-28 -z-10 h-[330px] w-[330px] rounded-full border border-slate-100 sm:right-[-45px] sm:h-[470px] sm:w-[470px]" />
      <div className="mx-auto grid max-w-7xl items-center gap-14 px-5 pb-20 pt-14 sm:px-8 sm:pb-24 sm:pt-20 lg:grid-cols-[1.05fr_0.95fr] lg:gap-16 lg:px-10 lg:pb-28 lg:pt-24">
        <div className="animate-rise-in">
          <div className="inline-flex items-center gap-2 rounded-full border border-emergency-100 bg-emergency-50 px-3.5 py-2 text-xs font-bold uppercase tracking-[0.12em] text-emergency-700">
            <span className="relative flex h-2 w-2"><span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-emergency-600 opacity-30" /><span className="relative inline-flex h-2 w-2 rounded-full bg-emergency-600" /></span>
            {t("hero.eyebrow")}
          </div>
          <h1 className="mt-7 max-w-3xl text-[clamp(2.65rem,6vw,4.8rem)] font-extrabold leading-[1.04] tracking-[-0.055em] text-navy-950">
            {t("hero.titlePrefix")} <span className="text-emergency-600">{t("hero.titleAccent")}</span>
          </h1>
          <p className="mt-6 max-w-xl text-base leading-8 text-ink-muted sm:text-lg">{t("hero.description")}</p>
          <div className="mt-9 flex flex-col gap-3 sm:flex-row sm:items-center">
            <a href="#emergency-categories" className="inline-flex min-h-14 items-center justify-center gap-3 rounded-2xl bg-emergency-600 px-7 text-base font-bold text-white transition hover:-translate-y-0.5 hover:bg-emergency-700 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emergency-700">{t("hero.reportButton")} <Icon name="arrow" size={19} /></a>
            <a href="#how-it-works" className="inline-flex min-h-14 items-center justify-center gap-2 rounded-2xl px-5 text-sm font-bold text-navy-800 transition hover:bg-surface-50">{t("hero.howLink")} <Icon name="arrowUpRight" size={17} /></a>
          </div>
          <div className="mt-9 flex items-center gap-3 border-t border-slate-200 pt-5 text-sm text-ink-muted">
            <span className="flex h-8 w-8 items-center justify-center rounded-full bg-navy-50 text-navy-700"><Icon name="shield" size={17} /></span>
            <span>{t("hero.note")}</span>
          </div>
        </div>
        <JourneyCard />
      </div>
      <div id="about" className="mx-auto max-w-7xl px-5 sm:px-8 lg:px-10">
        <div className="flex flex-col gap-4 border-t border-slate-200 py-7 sm:flex-row sm:items-center sm:justify-between">
          <p className="max-w-2xl text-sm leading-6 text-ink-muted">{t("hero.aboutDescription")}</p>
          <span className="inline-flex w-fit items-center gap-2 rounded-full bg-surface-50 px-3.5 py-2 text-xs font-semibold text-navy-800"><span className="h-1.5 w-1.5 rounded-full bg-navy-700" /> {t("hero.aboutPill")}</span>
        </div>
      </div>
    </section>
  );
}

export default Hero;
