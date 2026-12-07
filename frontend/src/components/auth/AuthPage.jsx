import { useState } from "react";
import AuthLayout from "./AuthLayout.jsx";
import CitizenRegistrationForm from "./CitizenRegistrationForm.jsx";
import LoginForm from "./LoginForm.jsx";
import RecoveryForm from "./RecoveryForm.jsx";
import ApplicationForm from "./ApplicationForm.jsx";
import CreateAdminAccountForm from "./CreateAdminAccountForm.jsx";

function initialPage() {
  const parameters = new URLSearchParams(window.location.search);
  if (parameters.get("auth") === "register") return "register";
  if (parameters.get("auth") === "recovery") return "recovery-password";
  if (parameters.get("auth") === "create-admin") return "create-admin";
  if (parameters.get("auth") === "rescue-team-application") return "rescue-team-application";
  if (parameters.get("auth") === "team-join-application") return "team-join-application";
  return "login";
}

function AuthPage({ onAuthenticated }) {
  const [page, setPage] = useState(initialPage);
  const [adminCreated, setAdminCreated] = useState(false);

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
    </AuthLayout>
  );
}

export default AuthPage;
