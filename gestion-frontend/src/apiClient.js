const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

function getStoredAuth() {
  const rawAuth = localStorage.getItem("gestionAuth");
  return rawAuth ? JSON.parse(rawAuth) : null;
}

async function request(path, options = {}) {
  const auth = getStoredAuth();
  const headers = {
    "Content-Type": "application/json",
    ...(options.headers || {})
  };

  if (auth?.token) {
    headers.Authorization = `${auth.tokenType || "Bearer"} ${auth.token}`;
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers
  });

  if (!response.ok) {
    let message = `Erreur HTTP ${response.status}`;

    try {
      const errorBody = await response.json();
      message = errorBody.message || errorBody.error || message;
    } catch {
      // Keep the generic message when the backend does not return JSON.
    }

    const error = new Error(message);
    error.status = response.status;
    throw error;
  }

  if (response.status === 204) {
    return null;
  }

  return response.json();
}

async function requestBlob(path) {
  const auth = getStoredAuth();
  const headers = {};

  if (auth?.token) {
    headers.Authorization = `${auth.tokenType || "Bearer"} ${auth.token}`;
  }

  const response = await fetch(`${API_BASE_URL}${path}`, { headers });

  if (!response.ok) {
    throw new Error(`Erreur HTTP ${response.status}`);
  }

  return response.blob();
}

async function requestFormData(path, formData) {
  const auth = getStoredAuth();
  const headers = {};

  if (auth?.token) {
    headers.Authorization = `${auth.tokenType || "Bearer"} ${auth.token}`;
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    method: "POST",
    headers,
    body: formData
  });

  if (!response.ok) {
    let message = `Erreur HTTP ${response.status}`;

    try {
      const errorBody = await response.json();
      message = errorBody.message || errorBody.error || message;
    } catch {
      // Keep the generic message when the backend does not return JSON.
    }

    const error = new Error(message);
    error.status = response.status;
    throw error;
  }

  return response.json();
}

export const apiClient = {
  preLogin(credentials) {
    return request("/api/auth/pre-login", {
      method: "POST",
      body: JSON.stringify(credentials)
    });
  },

  login(credentials) {
    return request("/api/auth/login", {
      method: "POST",
      body: JSON.stringify(credentials)
    });
  },

  getDashboard() {
    return request("/api/dashboard");
  },

  getStockReport(filters = {}) {
    const params = new URLSearchParams();
    const articleSearch = filters.articleSearch?.trim();

    if (articleSearch) {
      params.append("articleSearch", articleSearch);
    }
    if (filters.categorieId !== undefined && filters.categorieId !== null && String(filters.categorieId).trim() !== "") {
      params.append("categorieId", filters.categorieId);
    }
    if (filters.statutStock !== undefined && filters.statutStock !== null && String(filters.statutStock).trim() !== "") {
      params.append("statutStock", filters.statutStock);
    }
    if (filters.afficherAlertesSeulement) {
      params.append("afficherAlertesSeulement", "true");
    }

    const query = params.toString();
    return request(`/api/reports/stock${query ? `?${query}` : ""}`);
  },

  getStockReportUrl(url) {
    return request(url);
  },

  getArticles(includeInactive = false) {
    return request(`/api/articles${includeInactive ? "?includeInactive=true" : ""}`);
  },

  createArticle(article) {
    return request("/api/articles", {
      method: "POST",
      body: JSON.stringify(article)
    });
  },

  updateArticle(id, article) {
    return request(`/api/articles/${id}`, {
      method: "PUT",
      body: JSON.stringify(article)
    });
  },

  deleteArticle(id) {
    return request(`/api/articles/${id}`, {
      method: "DELETE"
    });
  },

  getStocks() {
    return request("/api/stocks");
  },

  getLowStocks() {
    return request("/api/stocks/low");
  },

  getStockMouvements() {
    return request("/api/stocks/mouvements");
  },

  getStockAvailableArticles() {
    return request("/api/stocks/articles-disponibles");
  },

  initStock(stock) {
    return request("/api/stocks/init", {
      method: "POST",
      body: JSON.stringify(stock)
    });
  },

  updateStock(id, stock) {
    return request(`/api/stocks/${id}`, {
      method: "PUT",
      body: JSON.stringify(stock)
    });
  },

  getPrix(includeHistorique = false) {
    return request(`/api/prix${includeHistorique ? "?includeHistorique=true" : ""}`);
  },

  getPrixArticle(articleId) {
    return request(`/api/prix/article/${articleId}`);
  },

  getPrixArticles() {
    return request("/api/prix/articles");
  },

  createPrix(prix) {
    return request("/api/prix", {
      method: "POST",
      body: JSON.stringify(prix)
    });
  },

  cloturerPrix(id, cloture) {
    return request(`/api/prix/${id}/cloturer`, {
      method: "PUT",
      body: JSON.stringify(cloture)
    });
  },

  getUnitesMesure(typeUnite = "") {
    return request(`/api/unites-mesure${typeUnite ? `?typeUnite=${encodeURIComponent(typeUnite)}` : ""}`);
  },

  getAgents(includeInactive = false) {
    return request(`/api/agents${includeInactive ? "?includeInactive=true" : ""}`);
  },

  createAgent(agent) {
    return request("/api/agents", {
      method: "POST",
      body: JSON.stringify(agent)
    });
  },

  updateAgent(id, agent) {
    return request(`/api/agents/${id}`, {
      method: "PUT",
      body: JSON.stringify(agent)
    });
  },

  deleteAgent(id) {
    return request(`/api/agents/${id}`, {
      method: "DELETE"
    });
  },

  getRoles() {
    return request("/api/roles");
  },

  createRole(role) {
    return request("/api/roles", {
      method: "POST",
      body: JSON.stringify(role)
    });
  },

  updateRole(id, role) {
    return request(`/api/roles/${id}`, {
      method: "PUT",
      body: JSON.stringify(role)
    });
  },

  deleteRole(id) {
    return request(`/api/roles/${id}`, {
      method: "DELETE"
    });
  },

  getPermissions(includeInactive = false) {
    return request(`/api/permissions${includeInactive ? "?includeInactive=true" : ""}`);
  },

  createPermission(permission) {
    return request("/api/permissions", {
      method: "POST",
      body: JSON.stringify(permission)
    });
  },

  updatePermission(id, permission) {
    return request(`/api/permissions/${id}`, {
      method: "PUT",
      body: JSON.stringify(permission)
    });
  },

  deletePermission(id) {
    return request(`/api/permissions/${id}`, {
      method: "DELETE"
    });
  },

  getCategories(includeInactive = false) {
    return request(`/api/categories${includeInactive ? "?includeInactive=true" : ""}`);
  },

  createCategorie(categorie) {
    return request("/api/categories", {
      method: "POST",
      body: JSON.stringify(categorie)
    });
  },

  updateCategorie(id, categorie) {
    return request(`/api/categories/${id}`, {
      method: "PUT",
      body: JSON.stringify(categorie)
    });
  },

  deleteCategorie(id) {
    return request(`/api/categories/${id}`, {
      method: "DELETE"
    });
  },

  getSuccursales(includeInactive = false) {
    return request(`/api/succursales${includeInactive ? "?includeInactive=true" : ""}`);
  },

  createSuccursale(succursale) {
    return request("/api/succursales", {
      method: "POST",
      body: JSON.stringify(succursale)
    });
  },

  updateSuccursale(id, succursale) {
    return request(`/api/succursales/${id}`, {
      method: "PUT",
      body: JSON.stringify(succursale)
    });
  },

  deleteSuccursale(id) {
    return request(`/api/succursales/${id}`, {
      method: "DELETE"
    });
  },

  getInventaires(statut = "") {
    return request(`/api/inventaires${statut ? `?statut=${encodeURIComponent(statut)}` : ""}`);
  },

  createInventaire(inventaire) {
    return request("/api/inventaires", {
      method: "POST",
      body: JSON.stringify(inventaire)
    });
  },

  getInventaire(id) {
    return request(`/api/inventaires/${id}`);
  },

  getInventaireLignes(id) {
    return request(`/api/inventaires/${id}/lignes`);
  },

  updateInventaireLigne(inventaireId, ligneId, ligne) {
    return request(`/api/inventaires/${inventaireId}/lignes/${ligneId}`, {
      method: "PUT",
      body: JSON.stringify(ligne)
    });
  },

  exportInventaireCsv(id) {
    return requestBlob(`/api/inventaires/${id}/export-csv`);
  },

  importInventaireCsv(id, file) {
    const formData = new FormData();
    formData.append("file", file);
    return requestFormData(`/api/inventaires/${id}/import-csv`, formData);
  },

  validateInventaire(id, payload) {
    return request(`/api/inventaires/${id}/validate`, {
      method: "PUT",
      body: JSON.stringify(payload || {})
    });
  },

  applyInventaireEcarts(id, payload) {
    return request(`/api/inventaires/${id}/apply-ecarts`, {
      method: "PUT",
      body: JSON.stringify(payload || {})
    });
  },

  getInventaireCorrections(statut = "") {
    return request(`/api/inventaire-corrections${statut ? `?statut=${encodeURIComponent(statut)}` : ""}`);
  },

  getInventaireCorrection(id) {
    return request(`/api/inventaire-corrections/${id}`);
  },

  createInventaireCorrection(correction) {
    return request("/api/inventaire-corrections", {
      method: "POST",
      body: JSON.stringify(correction)
    });
  },

  validerInventaireCorrection(id, payload) {
    return request(`/api/inventaire-corrections/${id}/valider`, {
      method: "PUT",
      body: JSON.stringify(payload || {})
    });
  },

  rejeterInventaireCorrection(id, payload) {
    return request(`/api/inventaire-corrections/${id}/rejeter`, {
      method: "PUT",
      body: JSON.stringify(payload || {})
    });
  },

  getTransferts() {
    return request("/api/transferts");
  },

  getTransfert(id) {
    return request(`/api/transferts/${id}`);
  },

  getTransfertStocksSource() {
    return request("/api/transferts/stocks-source");
  },

  getTransfertSuccursalesDestination() {
    return request("/api/transferts/succursales-destination");
  },

  createTransfert(transfert) {
    return request("/api/transferts", {
      method: "POST",
      body: JSON.stringify(transfert)
    });
  },

  updateTransfert(id, transfert) {
    return request(`/api/transferts/${id}`, {
      method: "PUT",
      body: JSON.stringify(transfert)
    });
  },

  validateTransfert(id) {
    return request(`/api/transferts/${id}/validate`, {
      method: "POST"
    });
  },

  cancelTransfert(id) {
    return request(`/api/transferts/${id}/cancel`, {
      method: "POST"
    });
  },

  getPartenaires(type = "", includeInactifs = false) {
    const params = new URLSearchParams();
    if (type) {
      params.set("type", type);
    }
    if (includeInactifs) {
      params.set("includeInactifs", "true");
    }
    const query = params.toString();
    return request(`/api/partenaires${query ? `?${query}` : ""}`);
  },

  getPartenaire(id) {
    return request(`/api/partenaires/${id}`);
  },

  createPartenaire(partenaire) {
    return request("/api/partenaires", {
      method: "POST",
      body: JSON.stringify(partenaire)
    });
  },

  updatePartenaire(id, partenaire) {
    return request(`/api/partenaires/${id}`, {
      method: "PUT",
      body: JSON.stringify(partenaire)
    });
  },

  deletePartenaire(id) {
    return request(`/api/partenaires/${id}`, {
      method: "DELETE"
    });
  },

  restorePartenaire(id) {
    return request(`/api/partenaires/${id}/restore`, {
      method: "PUT"
    });
  },

  getVentes() {
    return request("/api/ventes");
  },

  getVente(id) {
    return request(`/api/ventes/${id}`);
  },

  getVenteArticlesDisponibles() {
    return request("/api/ventes/articles-disponibles");
  },

  getVenteClients() {
    return request("/api/ventes/clients");
  },

  createVente(vente) {
    return request("/api/ventes", {
      method: "POST",
      body: JSON.stringify(vente)
    });
  },

  updateVente(id, vente) {
    return request(`/api/ventes/${id}`, {
      method: "PUT",
      body: JSON.stringify(vente)
    });
  },

  validateVente(id, payload) {
    return request(`/api/ventes/${id}/validate`, {
      method: "POST",
      body: JSON.stringify(payload || {})
    });
  },

  cancelVente(id, payload) {
    return request(`/api/ventes/${id}/cancel`, {
      method: "POST",
      body: JSON.stringify(payload || {})
    });
  },

  getAchats() {
    return request("/api/achats");
  },

  getAchat(id) {
    return request(`/api/achats/${id}`);
  },

  getAchatArticles() {
    return request("/api/achats/articles");
  },

  getAchatFournisseurs() {
    return request("/api/achats/fournisseurs");
  },

  createAchat(achat) {
    return request("/api/achats", {
      method: "POST",
      body: JSON.stringify(achat)
    });
  },

  updateAchat(id, achat) {
    return request(`/api/achats/${id}`, {
      method: "PUT",
      body: JSON.stringify(achat)
    });
  },

  validateAchat(id, payload) {
    return request(`/api/achats/${id}/validate`, {
      method: "POST",
      body: JSON.stringify(payload || {})
    });
  },

  cancelAchat(id, payload) {
    return request(`/api/achats/${id}/cancel`, {
      method: "POST",
      body: JSON.stringify(payload || {})
    });
  },

  getReglements() {
    return request("/api/reglements");
  },

  getReglementOperationsEnCours() {
    return request("/api/reglements/operations-en-cours");
  },

  createReglement(reglement) {
    return request("/api/reglements", {
      method: "POST",
      body: JSON.stringify(reglement)
    });
  },

  getJournalActivite(filters = {}) {
    const params = new URLSearchParams();
    Object.entries(filters).forEach(([key, value]) => {
      if (value !== undefined && value !== null && String(value).trim() !== "") {
        params.set(key, value);
      }
    });
    const query = params.toString();
    return request(`/api/journal-activite${query ? `?${query}` : ""}`);
  },

  getJournalActiviteDetail(id) {
    return request(`/api/journal-activite/${id}`);
  },

  getJournalModules() {
    return request("/api/journal-activite/modules");
  },

  getJournalActions() {
    return request("/api/journal-activite/actions");
  }
};
