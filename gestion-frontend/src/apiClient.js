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
  }
};
