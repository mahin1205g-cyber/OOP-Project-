import { createContext, useCallback, useContext, useLayoutEffect, useMemo, useState } from "react";
import en from "../locales/en.json";
import bn from "../locales/bn.json";

const PreferencesContext = createContext(null);
const dictionaries = { en, bn };

function readPreference(key, allowedValues, fallback) {
  try {
    const value = window.localStorage.getItem(key);
    return allowedValues.includes(value) ? value : fallback;
  } catch {
    return fallback;
  }
}

function getPathValue(dictionary, path) {
  return path.split(".").reduce((value, key) => value?.[key], dictionary);
}

export function PreferencesProvider({ children }) {
  const [theme, setTheme] = useState(() => {
    const bootstrapTheme = document.documentElement.dataset.theme;
    return bootstrapTheme === "dark" || bootstrapTheme === "light"
      ? bootstrapTheme
      : readPreference("serms-theme", ["light", "dark"], "light");
  });
  const [language, setLanguage] = useState(() => readPreference("serms-language", ["en", "bn"], "en"));

  const dictionary = dictionaries[language] ?? en;
  const t = useCallback((key) => {
    const value = getPathValue(dictionary, key);
    return typeof value === "string" ? value : key;
  }, [dictionary]);

  useLayoutEffect(() => {
    const root = document.documentElement;
    root.dataset.theme = theme;
    root.style.colorScheme = theme;
    try {
      window.localStorage.setItem("serms-theme", theme);
    } catch {
      // The selected theme still applies for this session if storage is unavailable.
    }
  }, [theme]);

  useLayoutEffect(() => {
    document.documentElement.lang = language === "bn" ? "bn" : "en";
    document.title = t("app.title");
    document.querySelector('meta[name="description"]')?.setAttribute("content", t("app.description"));
    try {
      window.localStorage.setItem("serms-language", language);
    } catch {
      // The selected language still applies for this session if storage is unavailable.
    }
  }, [language, t]);

  const value = useMemo(() => ({ theme, setTheme, language, setLanguage, t }), [theme, language, t]);
  return <PreferencesContext.Provider value={value}>{children}</PreferencesContext.Provider>;
}

export function usePreferences() {
  const context = useContext(PreferencesContext);
  if (!context) {
    throw new Error("usePreferences must be used inside PreferencesProvider");
  }
  return context;
}
