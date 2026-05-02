import { useEffect, useState } from "react";
import { apiClient } from "./apiClient";
import { getStatusLabel, isAdmin } from "./crudStatus";

const EMPTY_FORM = { code: "", libelle: "" };

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

export default function CategoriePage({ auth }) {
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editing, setEditing] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [showInactive, setShowInactive] = useState(false);

  const admin = isAdmin(auth);
  const canRead = hasPermission(auth, "CATEGORIE_READ");
  const canCreate = hasPermission(auth, "CATEGORIE_CREATE");
  const canUpdate = hasPermission(auth, "CATEGORIE_UPDATE");
  const canDelete = hasPermission(auth, "CATEGORIE_DELETE");
  const canSubmit = editing ? canUpdate : canCreate;

  async function loadCategories() {
    if (!canRead) return;
    setLoading(true);
    setError("");
    try {
      setCategories(await apiClient.getCategories(admin && showInactive));
    } catch {
      setError("Erreur lors du chargement des catégories");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadCategories();
  }, [canRead, showInactive, admin]);

  function updateField(name, value) {
    setForm((current) => ({ ...current, [name]: value }));
  }

  function startEdit(categorie) {
    setEditing(categorie);
    setForm({
      code: categorie.code || "",
      libelle: categorie.libelle || ""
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

    if (editing && !form.code.trim()) {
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
        await apiClient.updateCategorie(editing.id, { code: form.code, libelle: form.libelle });
        setSuccess("Catégorie modifiée avec succès");
      } else {
        await apiClient.createCategorie({ libelle: form.libelle });
        setSuccess("Catégorie créée avec succès");
        resetForm();
      }
      await loadCategories();
    } catch {
      setError(editing ? "Erreur lors de la modification de la catégorie" : "Erreur lors de la création de la catégorie");
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(categorie) {
    if (!canDelete || !window.confirm(`Supprimer ${categorie.libelle} ?`)) return;
    setLoading(true);
    setError("");
    setSuccess("");
    try {
      await apiClient.deleteCategorie(categorie.id);
      setSuccess("Catégorie supprimée avec succès");
      await loadCategories();
    } catch {
      setError("Erreur lors de la suppression de la catégorie");
    } finally {
      setLoading(false);
    }
  }

  if (!canRead) return <p>Permission CATEGORIE_READ requise.</p>;

  return (
    <section className="crud-page">
      <form className="crud-form" onSubmit={handleSubmit}>
        <h3>{editing ? "Modifier une catégorie" : "Créer une catégorie"}</h3>
        {editing && (
          <label>
            Code
            <input value={form.code} readOnly />
          </label>
        )}
        <input placeholder="Libellé" value={form.libelle} onChange={(event) => updateField("libelle", event.target.value)} required />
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
            <th>Libellé</th>
            {admin && <th>Statut</th>}
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {categories.map((categorie) => (
            <tr key={categorie.id}>
              <td>{categorie.code}</td>
              <td>{categorie.libelle}</td>
              {admin && <td>{getStatusLabel(categorie)}</td>}
              <td className="row-actions">
                {canUpdate && <button type="button" onClick={() => startEdit(categorie)}>Modifier</button>}
                {canDelete && <button type="button" className="danger" onClick={() => handleDelete(categorie)}>Supprimer</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
