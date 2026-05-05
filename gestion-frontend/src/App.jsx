import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { apiClient } from "./apiClient";
import AgentPage from "./AgentPage.jsx";
import ArticlePage from "./ArticlePage.jsx";
import CategoriePage from "./CategoriePage.jsx";
import PermissionPage from "./PermissionPage.jsx";
import RolePage from "./RolePage.jsx";
import SuccursalePage from "./SuccursalePage.jsx";
import StockPage from "./StockPage.jsx";
import PrixPage from "./PrixPage.jsx";
import InventairePage from "./InventairePage.jsx";
import InventaireCorrectionPage from "./InventaireCorrectionPage.jsx";
import TransfertPage from "./TransfertPage.jsx";
import PartenairePage from "./PartenairePage.jsx";
import VentePage from "./VentePage.jsx";
import AchatPage from "./AchatPage.jsx";
import ReglementPage from "./ReglementPage.jsx";
import JournalActivitePage from "./JournalActivitePage.jsx";
import DashboardPage from "./DashboardPage.jsx";
import StockReportPage from "./StockReportPage.jsx";

const STORAGE_KEY = "gestionAuth";

function getInitialAuth() {
  const rawAuth = localStorage.getItem(STORAGE_KEY);

  if (!rawAuth) {
    return null;
  }

  try {
    const auth = JSON.parse(rawAuth);
    return auth?.token ? auth : null;
  } catch {
    localStorage.removeItem(STORAGE_KEY);
    return null;
  }
}

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

export default function App() {
  const navigate = useNavigate();
  const [auth, setAuth] = useState(getInitialAuth);
  const [loginForm, setLoginForm] = useState({ login: "", password: "" });
  const [preLogin, setPreLogin] = useState(null);
  const [selectedSuccursaleId, setSelectedSuccursaleId] = useState("");
  const [activePage, setActivePage] = useState("articles");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const canReadAgents = hasPermission(auth, "AGENT_READ");
  const canReadRoles = hasPermission(auth, "ROLE_READ");
  const canReadPermissions = hasPermission(auth, "PERMISSION_READ");
  const canReadArticles = hasPermission(auth, "ARTICLE_READ");
  const canReadCategories = hasPermission(auth, "CATEGORIE_READ");
  const canReadSuccursales = hasPermission(auth, "SUCCURSALE_READ");
  const canReadStock = hasPermission(auth, "STOCK_READ");
  const canReadPrix = hasPermission(auth, "PRIX_READ");
  const canReadInventaires = hasPermission(auth, "INVENTAIRE_READ");
  const canReadInventaireCorrections = hasPermission(auth, "INVENTAIRE_READ");
  const canReadTransferts = hasPermission(auth, "TRANSFERT_READ");
  const canReadPartenaires = hasPermission(auth, "PARTENAIRE_READ");
  const canReadVentes = hasPermission(auth, "VENTE_READ");
  const canReadAchats = hasPermission(auth, "ACHAT_READ");
  const canReadReglements = hasPermission(auth, "REGLEMENT_READ");
  const canReadJournal = hasPermission(auth, "JOURNAL_READ");
  const canReadDashboard = hasPermission(auth, "DASHBOARD_READ");
  const canReadReports = hasPermission(auth, "REPORT_READ");

  const availablePages = useMemo(() => {
    const pages = [];

    if (canReadDashboard) {
      pages.push("dashboard");
    }

    if (canReadAgents) {
      pages.push("agents");
    }

    if (canReadRoles) {
      pages.push("roles");
    }

    if (canReadPermissions) {
      pages.push("permissions");
    }

    if (canReadSuccursales) {
      pages.push("succursales");
    }

    if (canReadArticles) {
      pages.push("articles");
    }

    if (canReadCategories) {
      pages.push("categories");
    }

    if (canReadPartenaires) {
      pages.push("partenaires");
    }

    if (canReadVentes) {
      pages.push("ventes");
    }

    if (canReadAchats) {
      pages.push("achats");
    }

    if (canReadReglements) {
      pages.push("reglements");
    }

    if (canReadStock) {
      pages.push("stock");
    }

    if (canReadPrix) {
      pages.push("prix");
    }

    if (canReadInventaires) {
      pages.push("inventaires");
    }

    if (canReadInventaireCorrections) {
      pages.push("inventaire-corrections");
    }

    if (canReadTransferts) {
      pages.push("transferts");
    }

    if (canReadJournal) {
      pages.push("journal");
    }

    if (canReadReports) {
      pages.push("stock-report");
    }

    return pages;
  }, [canReadDashboard, canReadAgents, canReadRoles, canReadPermissions, canReadSuccursales, canReadArticles, canReadCategories, canReadPartenaires, canReadVentes, canReadAchats, canReadReglements, canReadStock, canReadPrix, canReadInventaires, canReadInventaireCorrections, canReadTransferts, canReadJournal, canReadReports]);

  useEffect(() => {
    if (!auth?.token) {
      navigate("/login", { replace: true });
      return;
    }

    if (window.location.pathname === "/login") {
      navigate("/", { replace: true });
    }
  }, [auth, navigate]);

  useEffect(() => {
    if (auth && !availablePages.includes(activePage)) {
      setActivePage(availablePages[0] || "");
    }
  }, [auth, availablePages, activePage]);

  async function handlePreLogin(event) {
    event.preventDefault();
    setLoading(true);
    setError("");

    try {
      const response = await apiClient.preLogin(loginForm);
      const firstSuccursaleId = response.succursalesActives?.[0]?.id;

      setPreLogin(response);
      setSelectedSuccursaleId(firstSuccursaleId ? String(firstSuccursaleId) : "");
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleLogin(event) {
    event.preventDefault();
    setLoading(true);
    setError("");

    try {
      const response = await apiClient.login({
        ...loginForm,
        succursaleId: Number(selectedSuccursaleId)
      });
      localStorage.setItem(STORAGE_KEY, JSON.stringify(response));
      setAuth(response);
      setActivePage(getFirstAllowedPage(response));
      navigate("/", { replace: true });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function handleBackToCredentials() {
    setPreLogin(null);
    setSelectedSuccursaleId("");
    setError("");
  }

  function resetSessionState() {
    localStorage.removeItem(STORAGE_KEY);
    sessionStorage.clear();
    setAuth(null);
    setLoginForm({ login: "", password: "" });
    setPreLogin(null);
    setSelectedSuccursaleId("");
    setActivePage("articles");
    setLoading(false);
    setError("");
  }

  function handleLogout() {
    resetSessionState();
    navigate("/login", { replace: true });
  }

  if (!auth) {
    return (
      <main className="auth-page">
        <form className="login-panel" onSubmit={preLogin ? handleLogin : handlePreLogin}>
          <h1>Gestion API</h1>

          {!preLogin && (
            <>
              <label>
                Login
                <input
                  value={loginForm.login}
                  onChange={(event) => setLoginForm({ ...loginForm, login: event.target.value })}
                  autoComplete="username"
                  required
                />
              </label>

              <label>
                Mot de passe
                <input
                  type="password"
                  value={loginForm.password}
                  onChange={(event) => setLoginForm({ ...loginForm, password: event.target.value })}
                  autoComplete="current-password"
                  required
                />
              </label>
            </>
          )}

          {preLogin && (
            <>
              <div className="session-agent">
                <strong>{preLogin.prenom} {preLogin.nom}</strong>
                <span>{preLogin.roleCode}</span>
              </div>

              <label>
                Succursale de travail
                <select
                  value={selectedSuccursaleId}
                  onChange={(event) => setSelectedSuccursaleId(event.target.value)}
                  required
                >
                  {preLogin.succursalesActives?.map((succursale) => (
                    <option key={succursale.id} value={succursale.id}>
                      {succursale.codeSuccursale} - {succursale.nom}
                    </option>
                  ))}
                </select>
              </label>

              {preLogin.succursalesActives?.length === 0 && (
                <p className="error">Aucune succursale active disponible.</p>
              )}
            </>
          )}

          {error && <p className="error">{error}</p>}

          <div className="login-actions">
            {preLogin && (
              <button type="button" className="secondary" onClick={handleBackToCredentials} disabled={loading}>
                Retour
              </button>
            )}

            <button type="submit" disabled={loading || (preLogin && !selectedSuccursaleId)}>
              {loading ? "Connexion..." : preLogin ? "Se connecter" : "Continuer"}
            </button>
          </div>
        </form>
      </main>
    );
  }

  return (
    <main className="app-shell">
      <aside className="sidebar">
        <div>
          <h1>Gestion</h1>
          <p>{auth.prenom} {auth.nom}</p>
          <small>{auth.roleCode}</small>
          <small>{auth.succursaleCode} - {auth.succursaleNom}</small>
        </div>

        <nav className="sidebar-nav">
          {canReadDashboard && (
            <MenuSection title="Tableau de bord">
              <button className={activePage === "dashboard" ? "active" : ""} onClick={() => setActivePage("dashboard")}>
                Tableau de bord
              </button>
            </MenuSection>
          )}

          {(canReadAgents || canReadRoles || canReadPermissions || canReadSuccursales) && (
            <MenuSection title="Administration">
              {canReadAgents && <MenuButton active={activePage === "agents"} onClick={() => setActivePage("agents")}>Agents</MenuButton>}
              {canReadRoles && <MenuButton active={activePage === "roles"} onClick={() => setActivePage("roles")}>Rôles</MenuButton>}
              {canReadPermissions && <MenuButton active={activePage === "permissions"} onClick={() => setActivePage("permissions")}>Permissions</MenuButton>}
              {canReadSuccursales && <MenuButton active={activePage === "succursales"} onClick={() => setActivePage("succursales")}>Succursales</MenuButton>}
            </MenuSection>
          )}

          {(canReadArticles || canReadCategories) && (
            <MenuSection title="Catalogue">
              {canReadArticles && <MenuButton active={activePage === "articles"} onClick={() => setActivePage("articles")}>Articles</MenuButton>}
              {canReadCategories && <MenuButton active={activePage === "categories"} onClick={() => setActivePage("categories")}>Catégories</MenuButton>}
            </MenuSection>
          )}

          {canReadPartenaires && (
            <MenuSection title="Tiers">
              <MenuButton active={activePage === "partenaires"} onClick={() => setActivePage("partenaires")}>Partenaires</MenuButton>
            </MenuSection>
          )}

          {canReadVentes && (
            <MenuSection title="Vente">
              <MenuButton active={activePage === "ventes"} onClick={() => setActivePage("ventes")}>Vente / Caisse</MenuButton>
            </MenuSection>
          )}

          {canReadReglements && (
            <MenuSection title="Finances">
              <MenuButton active={activePage === "reglements"} onClick={() => setActivePage("reglements")}>Règlements</MenuButton>
            </MenuSection>
          )}

          {(canReadStock || canReadPrix || canReadInventaires || canReadTransferts || canReadAchats) && (
            <MenuSection title="Stock">
              {canReadStock && <MenuButton active={activePage === "stock"} onClick={() => setActivePage("stock")}>Stock</MenuButton>}
              {canReadAchats && <MenuButton active={activePage === "achats"} onClick={() => setActivePage("achats")}>Achats</MenuButton>}
              {canReadPrix && <MenuButton active={activePage === "prix"} onClick={() => setActivePage("prix")}>Prix</MenuButton>}
              {canReadInventaires && <MenuButton active={activePage === "inventaires"} onClick={() => setActivePage("inventaires")}>Inventaires</MenuButton>}
              {canReadInventaireCorrections && <MenuButton active={activePage === "inventaire-corrections"} onClick={() => setActivePage("inventaire-corrections")}>Corrections d'inventaire</MenuButton>}
              {canReadTransferts && <MenuButton active={activePage === "transferts"} onClick={() => setActivePage("transferts")}>Transferts</MenuButton>}
            </MenuSection>
          )}

          {canReadJournal && (
            <MenuSection title="Sécurité / Suivi">
              <MenuButton active={activePage === "journal"} onClick={() => setActivePage("journal")}>Journal d’activité</MenuButton>
            </MenuSection>
          )}

          {canReadReports && (
            <MenuSection title="États / Rapports">
              <MenuButton active={activePage === "stock-report"} onClick={() => setActivePage("stock-report")}>État du stock</MenuButton>
            </MenuSection>
          )}
        </nav>

        <button className="logout" onClick={handleLogout}>Déconnexion</button>
      </aside>

      <section className="content">
        <header>
          <div>
            <h2>{getPageTitle(activePage)}</h2>
            <p>API Spring Boot: http://localhost:8080</p>
          </div>
        </header>

        {error && <p className="error">{error}</p>}

        {!loading && availablePages.length === 0 && (
          <p>Aucune permission de lecture disponible pour ce compte.</p>
        )}

        {activePage === "agents" && canReadAgents && (
          <AgentPage auth={auth} />
        )}

        {activePage === "roles" && canReadRoles && (
          <RolePage auth={auth} />
        )}

        {activePage === "permissions" && canReadPermissions && (
          <PermissionPage auth={auth} />
        )}

        {activePage === "articles" && canReadArticles && (
          <ArticlePage auth={auth} />
        )}

        {activePage === "categories" && canReadCategories && (
          <CategoriePage auth={auth} />
        )}

        {activePage === "succursales" && canReadSuccursales && (
          <SuccursalePage auth={auth} />
        )}

        {activePage === "stock" && canReadStock && (
          <StockPage auth={auth} />
        )}

        {activePage === "prix" && canReadPrix && (
          <PrixPage auth={auth} />
        )}

        {activePage === "inventaires" && canReadInventaires && (
          <InventairePage auth={auth} />
        )}

        {activePage === "inventaire-corrections" && canReadInventaireCorrections && (
          <InventaireCorrectionPage auth={auth} />
        )}

        {activePage === "transferts" && canReadTransferts && (
          <TransfertPage auth={auth} />
        )}

        {activePage === "partenaires" && canReadPartenaires && (
          <PartenairePage auth={auth} />
        )}

        {activePage === "ventes" && canReadVentes && (
          <VentePage auth={auth} />
        )}

        {activePage === "achats" && canReadAchats && (
          <AchatPage auth={auth} />
        )}

        {activePage === "reglements" && canReadReglements && (
          <ReglementPage auth={auth} />
        )}

        {activePage === "journal" && canReadJournal && (
          <JournalActivitePage auth={auth} />
        )}

        {activePage === "dashboard" && canReadDashboard && (
          <DashboardPage auth={auth} />
        )}

        {activePage === "stock-report" && canReadReports && (
          <StockReportPage auth={auth} />
        )}
      </section>
    </main>
  );
}

function getFirstAllowedPage(auth) {
  if (hasPermission(auth, "DASHBOARD_READ")) {
    return "dashboard";
  }

  if (hasPermission(auth, "AGENT_READ")) {
    return "agents";
  }

  if (hasPermission(auth, "ROLE_READ")) {
    return "roles";
  }

  if (hasPermission(auth, "PERMISSION_READ")) {
    return "permissions";
  }

  if (hasPermission(auth, "SUCCURSALE_READ")) {
    return "succursales";
  }

  if (hasPermission(auth, "ARTICLE_READ")) {
    return "articles";
  }

  if (hasPermission(auth, "CATEGORIE_READ")) {
    return "categories";
  }

  if (hasPermission(auth, "REPORT_READ")) {
    return "stock-report";
  }

  return "";
}

function getPageTitle(page) {
  if (page === "agents") {
    return "Agents";
  }

  if (page === "roles") {
    return "Rôles";
  }

  if (page === "permissions") {
    return "Permissions";
  }

  if (page === "succursales") {
    return "Succursales";
  }

  if (page === "categories") {
    return "Catégories";
  }

  if (page === "stock") {
    return "Stock";
  }

  if (page === "prix") {
    return "Prix";
  }

  if (page === "inventaires") {
    return "Inventaires";
  }

  if (page === "inventaire-corrections") {
    return "Corrections d'inventaire";
  }

  if (page === "transferts") {
    return "Transferts";
  }

  if (page === "partenaires") {
    return "Partenaires";
  }

  if (page === "ventes") {
    return "Vente / Caisse";
  }

  if (page === "achats") {
    return "Achats / Réapprovisionnement";
  }

  if (page === "reglements") {
    return "Règlements / Paiements";
  }

  if (page === "journal") {
    return "Journal d’activité";
  }

  if (page === "dashboard") {
    return "Tableau de bord";
  }

  if (page === "stock-report") {
    return "État du stock";
  }

  return "Articles";
}

function MenuSection({ title, children }) {
  return (
    <div className="menu-section">
      <span>{title}</span>
      {children}
    </div>
  );
}

function MenuButton({ active, onClick, children }) {
  return (
    <button className={active ? "active" : ""} onClick={onClick}>
      {children}
    </button>
  );
}
