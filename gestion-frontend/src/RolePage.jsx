import { useEffect, useState } from "react";
import { apiClient } from "./apiClient";

const EMPTY_FORM = { code: "", libelle: "", permissionIds: [] };

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

function getPermissionsLoadMessage(error) {
  if (error.status === 401) {
    return "Session expirée, veuillez vous reconnecter";
  }

  if (error.status === 403) {
    return "Vous n’avez pas l’autorisation de consulter les permissions";
  }

  return "Erreur lors du chargement des permissions";
}

export default function RolePage({ auth }) {
  const [roles, setRoles] = useState([]);
  const [permissions, setPermissions] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editing, setEditing] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const canRead = hasPermission(auth, "ROLE_READ");
  const canCreate = hasPermission(auth, "ROLE_CREATE");
  const canUpdate = hasPermission(auth, "ROLE_UPDATE");
  const canDelete = hasPermission(auth, "ROLE_DELETE");
  const canSubmit = editing ? canUpdate : canCreate;

  async function loadRoles() {
    if (!canRead) return;
    setLoading(true);
    setError("");
    try {
      setRoles(await apiClient.getRoles());
    } catch {
      setError("Erreur lors du chargement des rôles");
    } finally {
      setLoading(false);
    }
  }

  async function loadPermissions() {
    try {
      setPermissions(await apiClient.getPermissions());
    } catch (err) {
      setError(getPermissionsLoadMessage(err));
    }
  }

  useEffect(() => {
    loadRoles();
    loadPermissions();
  }, [canRead]);

  function updateField(name, value) {
    setForm((current) => ({ ...current, [name]: value }));
  }

  function togglePermission(permissionId, checked) {
    setForm((current) => ({
      ...current,
      permissionIds: checked
        ? [...current.permissionIds, permissionId]
        : current.permissionIds.filter((id) => id !== permissionId)
    }));
  }

  function startEdit(role) {
    const selectedPermissionIds = permissions
      .filter((permission) => role.permissions?.includes(permission.code))
      .map((permission) => permission.id);

    setEditing(role);
    setForm({
      code: role.code || "",
      libelle: role.libelle || "",
      permissionIds: selectedPermissionIds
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
        await apiClient.updateRole(editing.id, form);
        setSuccess("Rôle modifié avec succès");
      } else {
        await apiClient.createRole(form);
        setSuccess("Rôle créé avec succès");
        resetForm();
      }
      await loadRoles();
    } catch {
      setError(editing ? "Erreur lors de la modification du rôle" : "Erreur lors de la création du rôle");
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(role) {
    if (!canDelete || !window.confirm(`Supprimer ${role.libelle} ?`)) return;
    setLoading(true);
    setError("");
    setSuccess("");
    try {
      await apiClient.deleteRole(role.id);
      setSuccess("Rôle supprimé avec succès");
      await loadRoles();
    } catch {
      setError("Erreur lors de la suppression du rôle");
    } finally {
      setLoading(false);
    }
  }

  if (!canRead) return <p>Permission ROLE_READ requise.</p>;

  return (
    <section className="crud-page">
      <form className="crud-form" onSubmit={handleSubmit}>
        <h3>{editing ? "Modifier un rôle" : "Créer un rôle"}</h3>
        <input placeholder="Code" value={form.code} onChange={(event) => updateField("code", event.target.value)} required />
        <input placeholder="Libellé" value={form.libelle} onChange={(event) => updateField("libelle", event.target.value)} required />

        <fieldset className="checkbox-group">
          <legend>Permissions</legend>
          {permissions.map((permission) => (
            <label key={permission.id} className="checkbox-row">
              <input
                type="checkbox"
                checked={form.permissionIds.includes(permission.id)}
                onChange={(event) => togglePermission(permission.id, event.target.checked)}
              />
              {permission.code} - {permission.libelle}
            </label>
          ))}
        </fieldset>

        <div className="form-actions">
          {editing && <button type="button" className="secondary" onClick={resetForm}>Annuler</button>}
          {canSubmit && <button type="submit" disabled={loading}>{editing ? "Modifier" : "Créer"}</button>}
        </div>
      </form>

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}
      {loading && <p>Chargement...</p>}

      <table>
        <thead>
          <tr>
            <th>Code</th>
            <th>Libellé</th>
            <th>Permissions</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {roles.map((role) => (
            <tr key={role.id}>
              <td>{role.code}</td>
              <td>{role.libelle}</td>
              <td>{role.permissions?.join(", ") || "-"}</td>
              <td className="row-actions">
                {canUpdate && <button type="button" onClick={() => startEdit(role)}>Modifier</button>}
                {canDelete && <button type="button" className="danger" onClick={() => handleDelete(role)}>Supprimer</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
