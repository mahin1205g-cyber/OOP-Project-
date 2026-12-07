export function apiErrorText(error, t) {
  if (error?.code && error.code !== "DEFAULT") {
    const key = `auth.errors.${error.code}`;
    const translated = t(key);
    if (translated !== key) return translated;
  }
  if (error?.status >= 500) return t("auth.errors.SERVER_FAILURE");
  if (error?.message) return error.message;
  if (error?.status) return t("auth.errors.HTTP_FAILURE").replace("{status}", String(error.status));
  return t("auth.errors.DEFAULT");
}

export function backendFieldErrors(error) {
  return error?.fieldErrors || {};
}
