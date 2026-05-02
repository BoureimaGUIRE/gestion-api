import { useEffect, useState } from "react";
import { apiClient } from "./apiClient";
import { getStatusLabel, isAdmin } from "./crudStatus";

const EMPTY_FORM = {
  codeAgent: "",
  nom: "",
  prenom: "",
  login: "",
  password: "",
  roleId: "",
  succursaleId: ""
};

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

function toPayload(form, editing) {
  const payload = {
    nom: form.nom,
    prenom: form.prenom,
    login: form.login,
    roleId: Number(form.roleId),
    succursaleId: form.succursaleId ? Number(form.succursaleId) : null
  };

  if (form.password) {
    payload.password = form.password;
  }

  if (editing) {
    payload.codeAgent = form.codeAgent;
  }

  return payload;
}

export default function AgentPage({ auth }) {
  const [agents, setAgents] = useState([]);
  const [roles, setRoles] = useState([]);
  const [succursales, setSuccursales] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editing, setEditing] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [showInactive, setShowInactive] = useState(false);

  const admin = isAdmin(auth);
  const canRead = hasPermission(auth, "AGENT_READ");
  const canCreate = hasPermission(auth, "AGENT_CREATE");
  const canUpdate = hasPermission(auth, "AGENT_UPDATE");
  const canDelete = hasPermission(auth, "AGENT_DELETE");
  const canSubmit = editing ? canUpdate : canCreate;
  const rolesById = new Map(roles.map((role) => [role.id, role]));
  const succursalesById = new Map(succursales.map((succursale) => [succursale.id, succursale]));

  async function loadAgents() {
    if (!canRead) {
      return;
    }

    setLoading(true);
    setError("");

    try {
      setAgents(await apiClient.getAgents(admin && showInactive));
    } catch {
      setError("Erreur lors du chargement des agents");
    } finally {
      setLoading(false);
    }
  }

  async function loadFormLists() {
    setError("");

    try {
      const [rolesResponse, succursalesResponse] = await Promise.all([
        apiClient.getRoles(),
        apiClient.getSuccursales()
      ]);

      setRoles(rolesResponse);
      setSuccursales(succursalesResponse);
    } catch {
      setError("Erreur lors du chargement des agents");
    }
  }

  useEffect(() => {
    loadAgents();
    loadFormLists();
  }, [canRead, showInactive, admin]);

  function updateField(name, value) {
    setForm((current) => ({ ...current, [name]: value }));
  }

  function startEdit(agent) {
    setEditing(agent);
    setSuccess("");
    setError("");
    setForm({
      codeAgent: agent.codeAgent || "",
      nom: agent.nom || "",
      prenom: agent.prenom || "",
      login: agent.login || "",
      password: "",
      roleId: agent.roleId ? String(agent.roleId) : "",
      succursaleId: agent.succursaleId ? String(agent.succursaleId) : ""
    });
  }

  function resetForm() {
    setEditing(null);
    setForm(EMPTY_FORM);
  }

  async function handleSubmit(event) {
    event.preventDefault();

    if (!form.nom.trim()) {
      setError("Nom obligatoire");
      return;
    }

    if (!form.prenom.trim()) {
      setError("Prénom obligatoire");
      return;
    }

    if (!form.login.trim()) {
      setError("Login obligatoire");
      return;
    }

    if (!form.roleId) {
      setError("Veuillez sélectionner un rôle");
      return;
    }

    if (!canSubmit) {
      setError("Permission insuffisante");
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      if (editing) {
        await apiClient.updateAgent(editing.id, toPayload(form, true));
        setSuccess("Agent modifié avec succès");
      } else {
        await apiClient.createAgent(toPayload(form, false));
        setSuccess("Agent créé avec succès");
        resetForm();
      }

      await loadAgents();
    } catch {
      setError(editing ? "Erreur lors de la modification de l’agent" : "Erreur lors de la création de l’agent");
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(agent) {
    if (!canDelete || !window.confirm(`Supprimer ${agent.login} ?`)) {
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.deleteAgent(agent.id);
      setSuccess("Agent supprimé avec succès");
      await loadAgents();
    } catch {
      setError("Erreur lors de la suppression de l’agent");
    } finally {
      setLoading(false);
    }
  }

  if (!canRead) {
    return <p>Permission AGENT_READ requise.</p>;
  }

  return (
    <section className="crud-page">
      <form className="crud-form" onSubmit={handleSubmit}>
        <h3>{editing ? "Modifier un agent" : "Créer un agent"}</h3>

        {editing && (
          <label>
            Code agent
            <input value={form.codeAgent} readOnly />
          </label>
        )}
        <input placeholder="Nom" value={form.nom} onChange={(event) => updateField("nom", event.target.value)} required />
        <input placeholder="Prénom" value={form.prenom} onChange={(event) => updateField("prenom", event.target.value)} required />
        <input placeholder="Login" value={form.login} onChange={(event) => updateField("login", event.target.value)} required />
        <input type="password" placeholder={editing ? "Nouveau mot de passe (optionnel)" : "Mot de passe"} value={form.password} onChange={(event) => updateField("password", event.target.value)} required={!editing} autoComplete="new-password" />

        <label>
          Rôle
          <select value={form.roleId} onChange={(event) => updateField("roleId", event.target.value)} required>
            <option value="">Sélectionner un rôle</option>
            {roles.map((role) => (
              <option key={role.id} value={role.id}>
                {role.libelle}
              </option>
            ))}
          </select>
        </label>

        <label>
          Succursale
          <select value={form.succursaleId} onChange={(event) => updateField("succursaleId", event.target.value)}>
            <option value="">Aucune succursale</option>
            {succursales.map((succursale) => (
              <option key={succursale.id} value={succursale.id}>
                {succursale.nom}
              </option>
            ))}
          </select>
        </label>

        <div className="form-actions">
          {editing && <button type="button" className="secondary" onClick={resetForm}>Annuler</button>}
          {canSubmit && <button type="submit" disabled={loading}>{editing ? "Modifier" : "Créer"}</button>}
        </div>
      </form>

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}
      {loading && <p>Chargement...</p>}

      {admin && (
        <label className="checkbox-row">
          <input type="checkbox" checked={showInactive} onChange={(event) => setShowInactive(event.target.checked)} />
          Afficher les éléments supprimés
        </label>
      )}

      <table>
        <thead>
          <tr>
            <th>Code</th>
            <th>Nom</th>
            <th>Prénom</th>
            <th>Login</th>
            <th>Rôle</th>
            <th>Succursale</th>
            {admin && <th>Statut</th>}
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {agents.map((agent) => (
            <tr key={agent.id}>
              <td>{agent.codeAgent}</td>
              <td>{agent.nom}</td>
              <td>{agent.prenom}</td>
              <td>{agent.login}</td>
              <td>{rolesById.get(agent.roleId)?.libelle || agent.roleId || "-"}</td>
              <td>{succursalesById.get(agent.succursaleId)?.nom || agent.succursaleId || "-"}</td>
              {admin && <td>{getStatusLabel(agent)}</td>}
              <td className="row-actions">
                {canUpdate && <button type="button" onClick={() => startEdit(agent)}>Modifier</button>}
                {canDelete && <button type="button" className="danger" onClick={() => handleDelete(agent)}>Supprimer</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
