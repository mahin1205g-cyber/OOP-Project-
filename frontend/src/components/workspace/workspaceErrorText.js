export function workspaceErrorText(error, t, fallbackKey = "actionFailed") {
  const serverMessage = typeof error?.message === "string" ? error.message.trim() : "";
  if ((error?.status === 409 || error?.status >= 500) && serverMessage) return serverMessage;

  if (error?.code) {
    const key = `workspace.apiErrors.${error.code}`;
    const translated = t(key);
    if (translated !== key) return translated;
  }
  if (serverMessage) return serverMessage;
  return t(fallbackKey);
}
