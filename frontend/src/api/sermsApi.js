const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || "http://localhost:8080").replace(/\/$/, "");

export class ApiError extends Error {
  constructor({ status = 0, code = "DEFAULT", message = "", fieldErrors = {}, data = null } = {}) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.code = code;
    this.fieldErrors = fieldErrors;
    this.data = data;
  }
}

async function request(path, { method = "GET", body, token } = {}) {
  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      method,
      headers: {
        ...(body ? { "Content-Type": "application/json" } : {}),
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      body: body ? JSON.stringify(body) : undefined,
      credentials: "omit",
    });
  } catch {
    throw new ApiError({ code: "NETWORK_ERROR" });
  }

  const contentType = response.headers.get("content-type") || "";
  const data = response.status === 204
    ? null
    : contentType.toLowerCase().includes("json")
      ? await response.json()
      : await response.text();

  if (!response.ok) {
    throw new ApiError({
      status: response.status,
      code: data?.code || "DEFAULT",
      message: data?.message || data?.detail || "",
      fieldErrors: data?.fieldErrors || {},
      data,
    });
  }
  return data;
}

export const sermsApi = {
  login: (credentials) => request("/api/auth/login", { method: "POST", body: credentials }),
  registerCitizen: (values) => request("/api/auth/register/citizen", { method: "POST", body: values }),
  getAdminSetupStatus: () => request("/api/auth/admin-setup"),
  createFirstAdmin: (values) => request("/api/auth/admin-setup", { method: "POST", body: values }),
  getAdminAccounts: (token) => request("/api/admin/accounts", { token }),
  createAdminAccount: (values, token) => request("/api/admin/accounts", { method: "POST", body: values, token }),
  requestPasswordRecovery: (values) => request("/api/auth/recover/password", { method: "POST", body: values }),
  requestUsernameRecovery: (values) => request("/api/auth/recover/username", { method: "POST", body: values }),
  resetPassword: (values) => request("/api/auth/recover/password/confirm", { method: "POST", body: values }),
  confirmUsernameRecovery: (values) => request("/api/auth/recover/username/confirm", { method: "POST", body: values }),
  get: (path, token) => request(path, { token }),
  post: (path, body, token) => request(path, { method: "POST", body, token }),
  put: (path, body, token) => request(path, { method: "PUT", body, token }),
  patch: (path, body, token) => request(path, { method: "PATCH", body, token }),
  delete: (path, token) => request(path, { method: "DELETE", token }),
};
