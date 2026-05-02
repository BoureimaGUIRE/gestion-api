import { useEffect, useState } from "react";
import { apiClient } from "./apiClient";
import { getStatusLabel, isAdmin } from "./crudStatus";

const EMPTY_FORM = {
  codeSuccursale: "",
  nom: "",
  quartier: "",
  ville: "",
  telephone: ""
};

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

function toPayload(form, editing) {
  const payload = {
    nom: form.nom,
    quartier: form.quartier || null,
    ville: form.ville || null,
    telephone: form.telephone || null
  };

  if (editing) {
    payload.codeSuccursale = form.codeSuccursale;
  }

  return payload;
}

export default function SuccursalePage({ auth }) {
  const [succursales, setSuccursales] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editing, setEditing] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [showInactive, setShowInactive] = useState(false);

  const admin = isAdmin(auth);
  const canRead = hasPermission(auth, "SUCCURSALE_READ");
  const canCreate = hasPermission(auth, "SUCCURSALE_CREATE");
  const canUpdate = hasPermission(auth, "SUCCURSALE_UPDATE");
  const canDelete = hasPermission(auth, "SUCCURSALE_DELETE");
  const canSubmit = editing ? canUpdate : canCreate;

  async function loadSuccursales() {
    if (!canRead) {
      return;
    }

    setLoading(true);
    setError("");

    try {
      setSuccursales(await apiClient.getSuccursales(admin && showInactive));
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadSuccursales();
  }, [canRead, showInactive, admin]);

  function updateField(name, value) {
    setForm((current) => ({ ...current, [name]: value }));
  }

  function startEdit(succursale) {
    setEditing(succursale);
    setSuccess("");
    setError("");
    setForm({
      codeSuccursale: succursale.codeSuccursale || "",
      nom: succursale.nom || "",
      quartier: succursale.quartier || "",
      ville: succursale.ville || "",
      telephone: succursale.telephone || ""
    });
  }

  function resetForm() {
    setEditing(null);
    setForm(EMPTY_FORM);
  }

  async function handleSubmit(event) {
    event.preventDefault();

    if (!canSubmit) {
      setError("Permission insuffisante");
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      if (editing) {
        await apiClient.updateSuccursale(editing.id, toPayload(form, true));
        setSuccess("Succursale modifiée avec succès");
      } else {
        await apiClient.createSuccursale(toPayload(form, false));
        setSuccess("Succursale créée avec succès");
        resetForm();
      }

      await loadSuccursales();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(succursale) {
    if (!canDelete || !window.confirm(`Supprimer ${succursale.nom} ?`)) {
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.deleteSuccursale(succursale.id);
      setSuccess("Succursale supprimée avec succès");
      await loadSuccursales();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  if (!canRead) {
    return <p>Permission SUCCURSALE_READ requise.</p>;
  }

  return (
    <section className="crud-page">
      <form className="crud-form" onSubmit={handleSubmit}>
        <h3>{editing ? "Modifier une succursale" : "Créer une succursale"}</h3>

        {editing && (
          <label>
            Code succursale
            <input value={form.codeSuccursale} readOnly />
          </label>
        )}
        <input placeholder="Nom" value={form.nom} onChange={(event) => updateField("nom", event.target.value)} required />
        <input placeholder="Quartier" value={form.quartier} onChange={(event) => updateField("quartier", event.target.value)} />
        <input placeholder="Ville" value={form.ville} onChange={(event) => updateField("ville", event.target.value)} />
        <input placeholder="Téléphone" value={form.telephone} onChange={(event) => updateField("telephone", event.target.value)} />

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
            <th>Quartier</th>
            <th>Ville</th>
            <th>Téléphone</th>
            {admin && <th>Statut</th>}
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {succursales.map((succursale) => (
            <tr key={succursale.id}>
              <td>{succursale.codeSuccursale}</td>
              <td>{succursale.nom}</td>
              <td>{succursale.quartier || "-"}</td>
              <td>{succursale.ville || "-"}</td>
              <td>{succursale.telephone || "-"}</td>
              {admin && <td>{getStatusLabel(succursale)}</td>}
              <td className="row-actions">
                {canUpdate && <button type="button" onClick={() => startEdit(succursale)}>Modifier</button>}
                {canDelete && <button type="button" className="danger" onClick={() => handleDelete(succursale)}>Supprimer</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
