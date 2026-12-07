export function workspaceErrorText(error, t, fallbackKey = "actionFailed") {
  if (error?.code) {
    const key = `workspace.apiErrors.${error.code}`;
    const translated = t(key);
    if (translated !== key) return translated;
  }
  return t(fallbackKey);
}
