import { useState } from "react";
import Navbar from "./components/Navbar.jsx";
import Sidebar from "./components/Sidebar.jsx";
import Dashboard from "./components/Dashboard.jsx";
import Hero from "./components/Hero.jsx";
import EmergencyCategories from "./components/EmergencyCategories.jsx";
import HowItWorks from "./components/HowItWorks.jsx";
import Footer from "./components/Footer.jsx";
import AuthPage from "./components/auth/AuthPage.jsx";
import CitizenEmergencyForm from "./components/workspace/CitizenEmergencyForm.jsx";
import MyReports from "./components/workspace/MyReports.jsx";
import AdminAssignments from "./components/workspace/AdminAssignments.jsx";
import RescueTeamWorklist from "./components/workspace/RescueTeamWorklist.jsx";
import NotificationsPage from "./components/workspace/NotificationsPage.jsx";
import RescueTeamManagement from "./components/workspace/RescueTeamManagement.jsx";
import AdminTeamList from "./components/workspace/AdminTeamList.jsx";
import ApplicationReview from "./components/workspace/ApplicationReview.jsx";
import AdminAccountManagement from "./components/workspace/AdminAccountManagement.jsx";
import TeamLeaderWorkspace from "./components/workspace/TeamLeaderWorkspace.jsx";
import TeamMemberManagement from "./components/workspace/TeamMemberManagement.jsx";
import { usePreferences } from "./contexts/PreferencesContext.jsx";

function App() {
  const [session, setSession] = useState(null);
  const [page, setPage] = useState("dashboard");
  const [activePage, setActivePage] = useState("dashboard");
  const [reportRefreshKey, setReportRefreshKey] = useState(0);
  const [sidebarCollapsed, setSidebarCollapsed] = useState(() => window.matchMedia("(max-width: 900px)").matches);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const { t } = usePreferences();

  function onAuthenticated(authenticatedSession) {
    const landingPage = authenticatedSession.user.teamLeader ? "teamLeadership" : "dashboard";
    setSession(authenticatedSession);
    setPage(landingPage);
    setActivePage(landingPage);
  }

  if (!session) {
    return <AuthPage onAuthenticated={onAuthenticated} />;
  }

  function navigateTo(key) {
    setActivePage(key);
    setMobileMenuOpen(false);

    if (key === "home") {
      setPage("home");
      window.setTimeout(() => document.getElementById("home")?.scrollIntoView({ behavior: "smooth", block: "start" }), 80);
      return;
    }

    setPage(key);
  }

  function logout() {
    setSession(null);
    setMobileMenuOpen(false);
    setPage("dashboard");
    setActivePage("dashboard");
  }

  const homePage = page === "home";
  const placeholderPage = page === "profile";

  return (
    <div className="serms-app-frame">
      <Navbar onOpenMenu={() => setMobileMenuOpen(true)} onHome={() => navigateTo("home")} onOpenNotifications={() => navigateTo("notifications")} sessionUser={session.user} onLogout={logout} />
      <div className="serms-workspace">
        <Sidebar
          activePage={activePage}
          onNavigate={navigateTo}
          collapsed={sidebarCollapsed}
          onToggleCollapse={() => setSidebarCollapsed((collapsed) => !collapsed)}
          mobileOpen={mobileMenuOpen}
          onClose={() => setMobileMenuOpen(false)}
          role={session.user.role}
          teamLeader={session.user.teamLeader}
        />
        <main className={`serms-main${homePage ? " is-home-page" : ""}`} key={page}>
          {page === "dashboard" && <Dashboard session={session} />}
          {page === "reportEmergency" && session.user.role === "CITIZEN" && <CitizenEmergencyForm session={session} onSubmitted={() => setReportRefreshKey((value) => value + 1)} />}
          {page === "myReports" && session.user.role === "CITIZEN" && <MyReports session={session} refreshKey={reportRefreshKey} />}
          {page === "emergencyQueue" && session.user.role === "ADMIN" && <AdminAssignments session={session} onManageTeams={() => navigateTo("teamManagement")} />}
          {page === "teamManagement" && session.user.role === "ADMIN" && <RescueTeamManagement session={session} />}
          {page === "teamList" && session.user.role === "ADMIN" && <AdminTeamList session={session} onManageTeams={() => navigateTo("teamManagement")} />}
          {page === "rescueTeamApplications" && session.user.role === "ADMIN" && <ApplicationReview session={session} />}
          {page === "adminManagement" && session.user.role === "ADMIN" && <AdminAccountManagement session={session} />}
          {page === "teamLeadership" && session.user.role === "RESCUE_TEAM" && session.user.teamLeader && <TeamLeaderWorkspace session={session} />}
          {page === "memberManagement" && session.user.role === "RESCUE_TEAM" && session.user.teamLeader && <TeamMemberManagement session={session} />}
          {page === "rescueAssignments" && session.user.role === "RESCUE_TEAM" && <RescueTeamWorklist session={session} />}
          {page === "notifications" && <NotificationsPage session={session} />}
          {placeholderPage && (
            <section className="dashboard-placeholder animate-rise-in">
              <h1>{t(`nav.${page}`)}</h1>
              <p>{t("dashboard.placeholderNotice")}</p>
            </section>
          )}
          {homePage && <>
            <Hero />
            <EmergencyCategories />
            <HowItWorks />
            <Footer />
          </>}
        </main>
      </div>
    </div>
  );
}

export default App;
