import { useEffect, useMemo, useState } from "react";
import { apiClient } from "./apiClient";
import { getStatusLabel, isAdmin } from "./crudStatus";

const EMPTY_FORM = { code: "", libelle: "", module: "" };
const DEFAULT_MODULES = [
  "AGENT",
  "ARTICLE",
  "CATEGORIE",
  "SUCCURSALE",
  "ROLE",
  "PERMISSION",
  "STOCK",
  "PRIX",
  "INVENTAIRE",
  "JOURNAL"
];

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

export default function PermissionPage({ auth }) {
  const [permissions, setPermissions] = useState([]);
  const [moduleFilter, setModuleFilter] = useState("");
  const [form, setForm] = useState(EMPTY_FORM);
  const [editing, setEditing] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [showInactive, setShowInactive] = useState(false);

  const admin = isAdmin(auth);
  const canRead = hasPermission(auth, "PERMISSION_READ");
  const canCreate = hasPermission(auth, "PERMISSION_CREATE");
  const canUpdate = hasPermission(auth, "PERMISSION_UPDATE");
  const canDelete = hasPermission(auth, "PERMISSION_DELETE");
  const canSubmit = editing ? canUpdate : canCreate;

  const modules = useMemo(
    () => [...new Set([...DEFAULT_MODULES, ...permissions.map((permission) => permission.module).filter(Boolean)])].sort(),
    [permissions]
  );
  const filteredPermissions = moduleFilter
    ? permissions.filter((permission) => permission.module === moduleFilter)
    : permissions;

  async function loadPermissions() {
    if (!canRead) return;
    setLoading(true);
    setError("");
    try {
      setPermissions(await apiClient.getPermissions(admin && showInactive));
    } catch {
      setError("Erreur lors du chargement des permissions");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadPermissions();
  }, [canRead, showInactive, admin]);

  function updateField(name, value) {
    setForm((current) => ({ ...current, [name]: value }));
  }

  function startEdit(permission) {
    setEditing(permission);
    setForm({
      code: permission.code || "",
      libelle: permission.libelle || "",
      module: permission.module || ""
    });
    setError("");
    setSuccess("");
  }

  function resetForm() {
    setEditing(null);
    setForm(EMPTY_FORM);
  }

  async function handleSubmit(event) {
    event.preventDefault();

    if (!form.code.trim()) {
      setError("Code obligatoire");
      return;
    }

    if (!form.libelle.trim()) {
      setError("Libellé obligatoire");
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      if (editing) {
        await apiClient.updatePermission(editing.id, { code: form.code, libelle: form.libelle, module: form.module });
        setSuccess("Permission modifiée avec succès");
      } else {
        await apiClient.createPermission({ code: form.code, libelle: form.libelle, module: form.module });
        setSuccess("Permission créée avec succès");
        resetForm();
      }
      await loadPermissions();
    } catch {
      setError(editing ? "Erreur lors de la modification de la permission" : "Erreur lors de la création de la permission");
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(permission) {
    if (!canDelete || !window.confirm(`Supprimer ${permission.libelle} ?`)) return;
    setLoading(true);
    setError("");
    setSuccess("");
    try {
      await apiClient.deletePermission(permission.id);
      setSuccess("Permission supprimée avec succès");
      await loadPermissions();
    } catch {
      setError("Erreur lors de la suppression de la permission");
    } finally {
      setLoading(false);
    }
  }

  if (!canRead) return <p>Permission PERMISSION_READ requise.</p>;

  return (
    <section className="crud-page">
      <form className="crud-form" onSubmit={handleSubmit}>
        <h3>{editing ? "Modifier une permission" : "Créer une permission"}</h3>
        <input placeholder="Code" value={form.code} onChange={(event) => updateField("code", event.target.value)} required />
        <input placeholder="Libellé" value={form.libelle} onChange={(event) => updateField("libelle", event.target.value)} required />
        <label>
          Module
          <select
            value={form.module}
            onChange={(event) => updateField("module", event.target.value)}
          >
            <option value="">Sélectionner un module</option>
            {modules.map((module) => (
              <option key={module} value={module}>{module}</option>
            ))}
          </select>
        </label>
        <div className="form-actions">
          {editing && <button type="button" className="secondary" onClick={resetForm}>Annuler</button>}
          {canSubmit && <button type="submit" disabled={loading}>{editing ? "Modifier" : "Créer"}</button>}
        </div>
      </form>

      <label className="filter-control">
        Filtrer par module
        <select value={moduleFilter} onChange={(event) => setModuleFilter(event.target.value)}>
          <option value="">Tous les modules</option>
          {modules.map((module) => (
            <option key={module} value={module}>{module}</option>
          ))}
        </select>
      </label>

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
            <th>Libellé</th>
            <th>Module</th>
            {admin && <th>Statut</th>}
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {filteredPermissions.map((permission) => (
            <tr key={permission.id}>
              <td>{permission.code}</td>
              <td>{permission.libelle}</td>
              <td>{permission.module || "-"}</td>
              {admin && <td>{getStatusLabel(permission)}</td>}
              <td className="row-actions">
                {canUpdate && <button type="button" onClick={() => startEdit(permission)}>Modifier</button>}
                {canDelete && <button type="button" className="danger" onClick={() => handleDelete(permission)}>Supprimer</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
