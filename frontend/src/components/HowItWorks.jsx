import Icon from "./Icon.jsx";
import { usePreferences } from "../contexts/PreferencesContext.jsx";

const steps = [
  { number: "01", icon: "steps", index: 0 },
  { number: "02", icon: "review", index: 1 },
  { number: "03", icon: "response", index: 2 },
];

function HowItWorks() {
  const { t } = usePreferences();
  return (
    <section id="how-it-works" className="theme-page-surface relative overflow-hidden py-20 sm:py-24 lg:py-28">
      <div className="mx-auto max-w-7xl px-5 sm:px-8 lg:px-10">
        <div className="mx-auto max-w-2xl text-center">
          <p className="text-xs font-extrabold uppercase tracking-[0.17em] text-emergency-700">{t("how.eyebrow")}</p>
          <h2 className="mt-3 text-3xl font-extrabold tracking-[-0.04em] text-navy-950 sm:text-4xl">{t("how.title")}</h2>
          <p className="mt-4 text-base leading-7 text-ink-muted">{t("how.description")}</p>
        </div>
        <div className="relative mt-14 grid gap-5 md:grid-cols-3">
          <div className="absolute left-[17%] right-[17%] top-11 hidden border-t border-dashed border-slate-300 md:block" />
          {steps.map((step, index) => (
            <article key={step.number} className="relative rounded-3xl border border-slate-200 bg-white p-6 transition duration-300 hover:-translate-y-1 hover:shadow-xl hover:shadow-navy-950/5 sm:p-8">
              <div className="relative flex items-center justify-between">
                <span className={`flex h-14 w-14 items-center justify-center rounded-2xl ${index === 1 ? "bg-emergency-50 text-emergency-700" : "bg-navy-50 text-navy-800"}`}><Icon name={step.icon} size={25} /></span>
                <span className="text-sm font-extrabold tracking-[0.12em] text-slate-300">{step.number}</span>
              </div>
              <h3 className="mt-8 text-xl font-bold tracking-tight text-navy-950">{t(`how.steps.${step.index}.title`)}</h3>
              <p className="mt-3 text-sm leading-7 text-ink-muted">{t(`how.steps.${step.index}.body`)}</p>
            </article>
          ))}
        </div>
        <div className="mt-12 overflow-hidden rounded-[28px] bg-navy-950 px-6 py-8 text-white sm:px-9 sm:py-10 lg:flex lg:items-center lg:justify-between lg:gap-12">
          <div className="max-w-2xl">
            <p className="text-xs font-extrabold uppercase tracking-[0.16em] text-red-300">{t("how.bannerEyebrow")}</p>
            <h3 className="mt-3 text-2xl font-extrabold tracking-[-0.03em] sm:text-3xl">{t("how.bannerTitle")}</h3>
            <p className="mt-3 text-sm leading-7 text-slate-300">{t("how.bannerBody")}</p>
          </div>
          <a href="#home" className="theme-inverse-button mt-6 inline-flex min-h-12 shrink-0 items-center justify-center gap-2 rounded-xl bg-white px-5 text-sm font-bold text-navy-950 transition hover:bg-surface-100 lg:mt-0">{t("how.topLink")} <Icon name="arrowUpRight" size={17} /></a>
        </div>
      </div>
    </section>
  );
}

export default HowItWorks;
