import Icon from "./Icon.jsx";
import { usePreferences } from "../contexts/PreferencesContext.jsx";

const categories = [
  { key: "flood", icon: "flood", number: "01", tone: "blue" },
  { key: "fire", icon: "fire", number: "02", tone: "red" },
  { key: "cyclone", icon: "cyclone", number: "03", tone: "blue" },
  { key: "earthquake", icon: "earthquake", number: "04", tone: "red" },
  { key: "other", icon: "other", number: "05", tone: "blue" },
];

function EmergencyCategories() {
  const { t } = usePreferences();
  return (
    <section id="services" className="bg-surface-50 py-20 sm:py-24 lg:py-28">
      <div id="emergency-categories" className="mx-auto max-w-7xl scroll-mt-28 px-5 sm:px-8 lg:px-10">
        <div className="flex flex-col gap-6 md:flex-row md:items-end md:justify-between">
          <div className="max-w-2xl">
            <p className="text-xs font-extrabold uppercase tracking-[0.17em] text-emergency-700">{t("categories.eyebrow")}</p>
            <h2 className="mt-3 text-3xl font-extrabold tracking-[-0.04em] text-navy-950 sm:text-4xl">{t("categories.title")}</h2>
            <p className="mt-4 max-w-xl text-base leading-7 text-ink-muted">{t("categories.description")}</p>
          </div>
          <p className="max-w-sm border-l-2 border-emergency-600 pl-4 text-sm leading-6 text-ink-muted">{t("categories.selectionNote")}</p>
        </div>
        <div className="mt-10 grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
          {categories.map((category) => (
            <article key={category.key} className="group relative min-h-[230px] overflow-hidden rounded-3xl border border-slate-200 bg-white p-5 transition duration-300 hover:-translate-y-1 hover:border-slate-300 hover:shadow-xl hover:shadow-navy-950/5 sm:p-6">
              <div className="flex items-start justify-between">
                <span className={`flex h-12 w-12 items-center justify-center rounded-2xl ${category.tone === "red" ? "bg-emergency-50 text-emergency-700" : "bg-navy-50 text-navy-800"}`}><Icon name={category.icon} size={24} /></span>
                <span className="text-xs font-bold tracking-[0.12em] text-slate-300">{category.number}</span>
              </div>
              <h3 className="mt-7 text-lg font-bold text-navy-950">{t(`categories.items.${category.key}.name`)}</h3>
              <p className="mt-2 text-sm leading-6 text-ink-muted">{t(`categories.items.${category.key}.description`)}</p>
              <span className="absolute -bottom-10 -right-10 h-28 w-28 rounded-full border-[18px] border-surface-50 transition duration-300 group-hover:scale-110" />
            </article>
          ))}
        </div>
        <div className="mt-8 flex flex-col gap-3 rounded-2xl border border-emergency-100 bg-white p-4 sm:flex-row sm:items-center sm:px-5">
          <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-emergency-50 text-emergency-700"><Icon name="other" size={18} /></span>
          <p className="text-sm leading-6 text-ink-muted"><span className="font-bold text-navy-950">{t("categories.dangerTitle")}</span> {t("categories.dangerBody")}</p>
        </div>
      </div>
    </section>
  );
}

export default EmergencyCategories;
