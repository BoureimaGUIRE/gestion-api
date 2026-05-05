import { useEffect, useMemo, useState } from "react";
import { apiClient } from "./apiClient";
import { getStatusLabel, isAdmin } from "./crudStatus";

const EMPTY_FORM = {
  typePartenaire: "CLIENT",
  nom: "",
  telephone1: "",
  telephone2: "",
  email: "",
  ifu: "",
  rccm: "",
  adresse: ""
};

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

export default function PartenairePage({ auth }) {
  const [partenaires, setPartenaires] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editing, setEditing] = useState(null);
  const [typeFilter, setTypeFilter] = useState("");
  const [search, setSearch] = useState("");
  const [showInactive, setShowInactive] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const admin = isAdmin(auth);
  const canRead = hasPermission(auth, "PARTENAIRE_READ");
  const canCreate = hasPermission(auth, "PARTENAIRE_CREATE");
  const canUpdate = hasPermission(auth, "PARTENAIRE_UPDATE");
  const canDelete = hasPermission(auth, "PARTENAIRE_DELETE");
  const canSubmit = editing ? canUpdate : canCreate;
  const normalizedSearch = normalizeSearch(search);
  const filteredPartenaires = useMemo(
    () => normalizedSearch
      ? partenaires.filter((partenaire) => partenaireMatchesSearch(partenaire, normalizedSearch))
      : partenaires,
    [partenaires, normalizedSearch]
  );

  async function loadPartenaires() {
    if (!canRead) {
      return;
    }

    setLoading(true);
    setError("");

    try {
      setPartenaires(await apiClient.getPartenaires(typeFilter, admin && showInactive));
    } catch (err) {
      console.error("Erreur lors du chargement des partenaires", err);
      setError("Erreur lors du chargement des partenaires");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadPartenaires();
  }, [canRead, typeFilter, showInactive, admin]);

  function updateField(name, value) {
    setForm((current) => ({ ...current, [name]: value }));
  }

  function startEdit(partenaire) {
    setEditing(partenaire);
    setForm({
      typePartenaire: partenaire.typePartenaire || "CLIENT",
      nom: partenaire.nom || "",
      telephone1: partenaire.telephone1 || "",
      telephone2: partenaire.telephone2 || "",
      email: partenaire.email || "",
      ifu: partenaire.ifu || "",
      rccm: partenaire.rccm || "",
      adresse: partenaire.adresse || ""
    });
    setError("");
    setSuccess("");
  }

  function resetForm() {
    setEditing(null);
    setForm(EMPTY_FORM);
  }

  function validateForm() {
    if (!form.typePartenaire) {
      return "Type partenaire obligatoire";
    }
    if (!form.nom.trim()) {
      return "Nom obligatoire";
    }
    if (!form.telephone1.trim()) {
      return "Téléphone 1 obligatoire";
    }
    if (form.email.trim() && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim())) {
      return "Email invalide";
    }
    return "";
  }

  async function handleSubmit(event) {
    event.preventDefault();

    const validationMessage = validateForm();
    if (validationMessage) {
      setSuccess("");
      setError(validationMessage);
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      const payload = {
        typePartenaire: form.typePartenaire,
        nom: form.nom.trim(),
        telephone1: form.telephone1.trim(),
        telephone2: normalizeOptionalText(form.telephone2),
        email: normalizeOptionalText(form.email),
        ifu: normalizeOptionalText(form.ifu),
        rccm: normalizeOptionalText(form.rccm),
        adresse: normalizeOptionalText(form.adresse)
      };

      if (editing) {
        await apiClient.updatePartenaire(editing.id, payload);
        setSuccess("Partenaire modifié avec succès");
      } else {
        await apiClient.createPartenaire(payload);
        setSuccess("Partenaire créé avec succès");
      }

      resetForm();
      await loadPartenaires();
    } catch (err) {
      setError(err.message || (editing ? "Erreur lors de la modification du partenaire" : "Erreur lors de la création du partenaire"));
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(partenaire) {
    if (!canDelete || !window.confirm(`Supprimer ${partenaire.nom} ?`)) {
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.deletePartenaire(partenaire.id);
      setSuccess("Partenaire supprimé avec succès");
      await loadPartenaires();
    } catch (err) {
      setError(err.message || "Erreur lors de la suppression du partenaire");
    } finally {
      setLoading(false);
    }
  }

  async function handleRestore(partenaire) {
    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.restorePartenaire(partenaire.id);
      setSuccess("Partenaire restauré avec succès");
      await loadPartenaires();
    } catch (err) {
      setError(err.message || "Erreur lors de la restauration du partenaire");
    } finally {
      setLoading(false);
    }
  }

  if (!canRead) {
    return <p>Permission PARTENAIRE_READ requise.</p>;
  }

  return (
    <section className="crud-page partenaire-page">
      <form className="crud-form partenaire-form" onSubmit={handleSubmit}>
        <h3>{editing ? "Modifier un partenaire" : "Créer un partenaire"}</h3>

        {editing && (
          <label>
            Code
            <input value={editing.codePartenaire || ""} readOnly />
          </label>
        )}

        <label>
          Type partenaire
          <select value={form.typePartenaire} onChange={(event) => updateField("typePartenaire", event.target.value)} required>
            <option value="CLIENT">Client</option>
            <option value="FOURNISSEUR">Fournisseur</option>
          </select>
        </label>

        <label>
          Nom
          <input value={form.nom} onChange={(event) => updateField("nom", event.target.value)} required />
        </label>

        <label>
          Téléphone 1
          <input value={form.telephone1} onChange={(event) => updateField("telephone1", event.target.value)} required />
        </label>

        <label>
          Téléphone 2
          <input value={form.telephone2} onChange={(event) => updateField("telephone2", event.target.value)} />
        </label>

        <label>
          Email
          <input type="email" value={form.email} onChange={(event) => updateField("email", event.target.value)} />
        </label>

        <label>
          IFU
          <input value={form.ifu} onChange={(event) => updateField("ifu", event.target.value)} />
        </label>

        <label>
          RCCM
          <input value={form.rccm} onChange={(event) => updateField("rccm", event.target.value)} />
        </label>

        <label className="span-2">
          Adresse
          <input value={form.adresse} onChange={(event) => updateField("adresse", event.target.value)} />
        </label>

        <div className="form-actions">
          {editing && <button type="button" className="secondary" onClick={resetForm}>Annuler</button>}
          {canSubmit && <button type="submit" disabled={loading}>{editing ? "Modifier" : "Créer partenaire"}</button>}
        </div>
      </form>

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}
      {loading && <p>Chargement...</p>}

      <div className="form-actions partenaire-filters">
        <button type="button" className={typeFilter === "" ? "" : "secondary"} onClick={() => setTypeFilter("")}>Tous</button>
        <button type="button" className={typeFilter === "CLIENT" ? "" : "secondary"} onClick={() => setTypeFilter("CLIENT")}>Clients</button>
        <button type="button" className={typeFilter === "FOURNISSEUR" ? "" : "secondary"} onClick={() => setTypeFilter("FOURNISSEUR")}>Fournisseurs</button>
      </div>

      <div className="search-panel">
        <label>
          Recherche
          <input
            placeholder="Rechercher par code, nom, téléphone, email, IFU ou RCCM..."
            value={search}
            onChange={(event) => setSearch(event.target.value)}
          />
        </label>
        <button type="button" className="secondary reset-search-button" onClick={() => setSearch("")} disabled={!search}>
          Réinitialiser
        </button>
      </div>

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
            <th>Type</th>
            <th>Téléphone 1</th>
            <th>Téléphone 2</th>
            <th>Email</th>
            <th>IFU</th>
            <th>RCCM</th>
            <th>Adresse</th>
            {admin && <th>Statut</th>}
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {filteredPartenaires.map((partenaire) => (
            <tr key={partenaire.id}>
              <td>{partenaire.codePartenaire}</td>
              <td>{partenaire.nom}</td>
              <td>{partenaire.typePartenaireLibelle || formatType(partenaire.typePartenaire)}</td>
              <td>{partenaire.telephone1 || "-"}</td>
              <td>{partenaire.telephone2 || "-"}</td>
              <td>{partenaire.email || "-"}</td>
              <td>{partenaire.ifu || "-"}</td>
              <td>{partenaire.rccm || "-"}</td>
              <td>{partenaire.adresse || "-"}</td>
              {admin && <td>{getStatusLabel(partenaire)}</td>}
              <td className="row-actions">
                {canUpdate && <button type="button" onClick={() => startEdit(partenaire)}>Modifier</button>}
                {canDelete && partenaire.actif !== false && <button type="button" className="danger" onClick={() => handleDelete(partenaire)}>Supprimer</button>}
                {admin && canUpdate && partenaire.actif === false && <button type="button" className="secondary" onClick={() => handleRestore(partenaire)}>Restaurer</button>}
              </td>
            </tr>
          ))}
          {filteredPartenaires.length === 0 && (
            <tr>
              <td colSpan={admin ? 11 : 10}>Aucun partenaire trouvé</td>
            </tr>
          )}
        </tbody>
      </table>
    </section>
  );
}

function partenaireMatchesSearch(partenaire, search) {
  return [
    partenaire.codePartenaire,
    partenaire.nom,
    partenaire.telephone1,
    partenaire.telephone2,
    partenaire.email,
    partenaire.ifu,
    partenaire.rccm
  ].some((value) => normalizeSearch(value).includes(search));
}

function formatType(type) {
  if (type === "CLIENT") return "Client";
  if (type === "FOURNISSEUR") return "Fournisseur";
  return type || "-";
}

function normalizeSearch(value) {
  return (value || "").trim().toLowerCase();
}

function normalizeOptionalText(value) {
  return value === null || value === undefined || value.trim() === "" ? null : value.trim();
}
