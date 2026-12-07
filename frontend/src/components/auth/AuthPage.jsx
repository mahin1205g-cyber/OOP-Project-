import { useEffect, useState } from "react";
import AuthLayout from "./AuthLayout.jsx";
import CitizenRegistrationForm from "./CitizenRegistrationForm.jsx";
import LoginForm from "./LoginForm.jsx";
import RecoveryForm from "./RecoveryForm.jsx";
import ApplicationForm from "./ApplicationForm.jsx";
import CreateAdminAccountForm from "./CreateAdminAccountForm.jsx";

function readRecoveryLink() {
  const parameters = new URLSearchParams(window.location.hash.slice(1));
  const recovery = parameters.get("recovery");
  if (recovery === "password" && parameters.has("token")) {
    return { page: "reset-password", token: parameters.get("token") };
  }
  if (recovery === "username" && parameters.has("token")) {
    return { page: "verify-username", token: parameters.get("token") };
  }
  return { page: null, token: "" };
}

function initialPage(recoveryLink) {
  if (recoveryLink.page) return recoveryLink.page;
  const parameters = new URLSearchParams(window.location.search);
  if (parameters.get("auth") === "register") return "register";
  if (parameters.get("auth") === "recovery") return "recovery-password";
  if (parameters.get("auth") === "create-admin") return "create-admin";
  if (parameters.get("auth") === "rescue-team-application") return "rescue-team-application";
  if (parameters.get("auth") === "team-join-application") return "team-join-application";
  return "login";
}

function AuthPage({ onAuthenticated }) {
  const [recoveryLink] = useState(readRecoveryLink);
  const [page, setPage] = useState(() => initialPage(recoveryLink));
  const [recoveryToken] = useState(recoveryLink.token);
  const [adminCreated, setAdminCreated] = useState(false);

  useEffect(() => {
    if (recoveryToken) window.history.replaceState({}, "", window.location.pathname);
  }, [recoveryToken]);

  function navigate(nextPage, options = {}) {
    setPage(nextPage);
    setAdminCreated(Boolean(options.adminCreated));
    window.history.replaceState({}, "", window.location.pathname);
  }

  return (
    <AuthLayout onBackToLogin={page === "login" ? undefined : () => navigate("login")}>
      {page === "login" && <LoginForm onAuthenticated={onAuthenticated} onNavigate={navigate} adminCreated={adminCreated} />}
      {page === "register" && <CitizenRegistrationForm onAuthenticated={onAuthenticated} onNavigate={navigate} />}
      {page === "create-admin" && <CreateAdminAccountForm onNavigate={navigate} />}
      {page.startsWith("recovery-") && <RecoveryForm mode={page} onNavigate={navigate} />}
      {["rescue-team-application", "team-join-application"].includes(page)
        && <ApplicationForm mode={page} onNavigate={navigate} />}
      {(page === "reset-password" || page === "verify-username") && <RecoveryForm mode={page} token={recoveryToken} onNavigate={navigate} />}
    </AuthLayout>
  );
}

export default AuthPage;
