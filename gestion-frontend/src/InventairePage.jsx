import { useEffect, useMemo, useState } from "react";
import { apiClient } from "./apiClient";

const EMPTY_FORM = {
  dateInventaire: "",
  commentaire: ""
};

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

export default function InventairePage({ auth }) {
  const [inventaires, setInventaires] = useState([]);
  const [selectedInventaire, setSelectedInventaire] = useState(null);
  const [lignes, setLignes] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [ligneEdits, setLigneEdits] = useState({});
  const [search, setSearch] = useState("");
  const [importFile, setImportFile] = useState(null);
  const [importResult, setImportResult] = useState(null);
  const [showCorrectionForm, setShowCorrectionForm] = useState(false);
  const [correctionForm, setCorrectionForm] = useState({ motif: "", typeCorrection: "ERREUR_SAISIE", priorite: "NORMALE" });
  const [correctionLines, setCorrectionLines] = useState({});
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const canRead = hasPermission(auth, "INVENTAIRE_READ");
  const canCreate = hasPermission(auth, "INVENTAIRE_CREATE");
  const canUpdate = hasPermission(auth, "INVENTAIRE_UPDATE");
  const canValidate = hasPermission(auth, "INVENTAIRE_VALIDATE");
  const canApplyEcarts = hasPermission(auth, "INVENTAIRE_APPLY_ECARTS");
  const normalizedSearch = normalizeSearch(search);
  const filteredLignes = useMemo(
    () => normalizedSearch ? lignes.filter((ligne) => ligneMatchesSearch(ligne, normalizedSearch)) : lignes,
    [lignes, normalizedSearch]
  );

  async function loadInventaires() {
    if (!canRead) return;
    setLoading(true);
    setError("");
    try {
      setInventaires(await apiClient.getInventaires());
    } catch {
      setError("Erreur lors du chargement des inventaires");
    } finally {
      setLoading(false);
    }
  }

  async function loadLignes(inventaire) {
    setSelectedInventaire(inventaire);
    setImportResult(null);
    setImportFile(null);
    setError("");
    try {
      const response = await apiClient.getInventaireLignes(inventaire.id);
      setLignes(response);
      setLigneEdits(Object.fromEntries(response.map((ligne) => [ligne.id, toInputValue(ligne.quantitePhysique)])));
    } catch {
      setError("Erreur lors du chargement des lignes d'inventaire");
    }
  }

  useEffect(() => {
    loadInventaires();
  }, [canRead]);

  function updateField(name, value) {
    setForm((current) => ({ ...current, [name]: value }));
  }

  async function handleCreate(event) {
    event.preventDefault();
    if (!canCreate) return setError("Permission INVENTAIRE_CREATE requise");
    setLoading(true);
    setError("");
    setSuccess("");
    try {
      await apiClient.createInventaire({
        dateInventaire: form.dateInventaire,
        commentaire: normalizeOptionalText(form.commentaire)
      });
      setForm(EMPTY_FORM);
      setSuccess("Inventaire créé avec succès");
      await loadInventaires();
    } catch (err) {
      setError(err.message || "Erreur lors de la création de l'inventaire");
    } finally {
      setLoading(false);
    }
  }

  async function handleUpdateLigne(ligne) {
    if (!canUpdate) return setError("Permission INVENTAIRE_UPDATE requise");
    setError("");
    setSuccess("");
    try {
      const updated = await apiClient.updateInventaireLigne(selectedInventaire.id, ligne.id, {
        quantitePhysique: Number(ligneEdits[ligne.id])
      });
      setLignes((current) => current.map((item) => item.id === updated.id ? updated : item));
      setSuccess("Quantité physique mise à jour");
      await refreshSelectedInventaire();
    } catch (err) {
      setError(err.message || "Erreur lors de la mise à jour de la ligne");
    }
  }

  async function refreshSelectedInventaire() {
    if (!selectedInventaire) return;
    const refreshed = await apiClient.getInventaire(selectedInventaire.id);
    setSelectedInventaire(refreshed);
    setInventaires((current) => current.map((item) => item.id === refreshed.id ? refreshed : item));
  }

  async function handleExport(inventaire) {
    try {
      const blob = await apiClient.exportInventaireCsv(inventaire.id);
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = `inventaire-${inventaire.id}.csv`;
      link.click();
      URL.revokeObjectURL(url);
    } catch {
      setError("Erreur lors de l'export CSV");
    }
  }

  async function handleImport(event) {
    event.preventDefault();
    if (!importFile || !selectedInventaire) return;
    setError("");
    setSuccess("");
    try {
      const result = await apiClient.importInventaireCsv(selectedInventaire.id, importFile);
      setSuccess("CSV importé avec succès");
      const response = await apiClient.getInventaireLignes(selectedInventaire.id);
      setLignes(response);
      setLigneEdits(Object.fromEntries(response.map((ligne) => [ligne.id, toInputValue(ligne.quantitePhysique)])));
      await refreshSelectedInventaire();
      setImportResult(result);
    } catch (err) {
      setError(err.message || "Erreur lors de l'import CSV");
    }
  }

  async function handleValidate(inventaire) {
    if (!window.confirm("Voulez-vous valider cet inventaire ? Après validation, les lignes ne seront plus modifiables.")) return;
    const commentaireValidation = window.prompt("Commentaire de validation", "") || "";
    try {
      const response = await apiClient.validateInventaire(inventaire.id, { commentaireValidation });
      setSuccess("Inventaire validé avec succès");
      setInventaires((current) => current.map((item) => item.id === response.id ? response : item));
      if (selectedInventaire?.id === response.id) setSelectedInventaire(response);
    } catch (err) {
      setError(err.message || "Erreur lors de la validation de l'inventaire");
    }
  }

  async function handleApplyEcarts(inventaire) {
    if (!window.confirm("Voulez-vous appliquer les écarts au stock ? Cette action modifiera les quantités en stock.")) return;
    const commentaireApplicationEcarts = window.prompt("Commentaire d'application des écarts", "") || "";
    try {
      const response = await apiClient.applyInventaireEcarts(inventaire.id, { commentaireApplicationEcarts });
      setSuccess("Écarts appliqués avec succès");
      setInventaires((current) => current.map((item) => item.id === response.id ? response : item));
      if (selectedInventaire?.id === response.id) setSelectedInventaire(response);
    } catch (err) {
      setError(err.message || "Erreur lors de l'application des écarts");
    }
  }

  function updateCorrectionLine(ligne, checked) {
    setCorrectionLines((current) => {
      const next = { ...current };
      if (checked) {
        next[ligne.id] = {
          inventaireLigneId: ligne.id,
          articleCode: ligne.articleCode,
          articleNomAffichage: ligne.articleNomAffichage || ligne.articleNom,
          quantiteTheorique: ligne.quantiteTheorique,
          quantitePhysiqueActuelle: ligne.quantitePhysique,
          quantitePhysiqueApres: toInputValue(ligne.quantitePhysique),
          commentaire: ""
        };
      } else {
        delete next[ligne.id];
      }
      return next;
    });
  }

  async function handleCreateCorrection(event) {
    event.preventDefault();
    setError("");
    setSuccess("");

    const lignes = Object.values(correctionLines).map((ligne) => ({
      inventaireLigneId: ligne.inventaireLigneId,
      quantitePhysiqueApres: Number(ligne.quantitePhysiqueApres),
      commentaire: normalizeOptionalText(ligne.commentaire)
    }));

    if (!correctionForm.motif.trim()) {
      setSuccess("");
      setError("Motif de correction obligatoire");
      return;
    }

    if (lignes.length === 0) {
      setSuccess("");
      setError("Veuillez sélectionner au moins une ligne à corriger");
      return;
    }

    try {
      await apiClient.createInventaireCorrection({
        inventaireId: selectedInventaire.id,
        motif: correctionForm.motif.trim(),
        typeCorrection: normalizeOptionalText(correctionForm.typeCorrection),
        priorite: correctionForm.priorite,
        lignes
      });
      setShowCorrectionForm(false);
      setCorrectionForm({ motif: "", typeCorrection: "ERREUR_SAISIE", priorite: "NORMALE" });
      setCorrectionLines({});
      const response = await apiClient.getInventaireLignes(selectedInventaire.id);
      setLignes(response);
      setLigneEdits(Object.fromEntries(response.map((ligne) => [ligne.id, toInputValue(ligne.quantitePhysique)])));
      await refreshSelectedInventaire();
      setError("");
      setSuccess("Correction soumise avec succès");
    } catch (err) {
      setSuccess("");
      setError(err.message || "Erreur lors de la soumission de la correction");
    }
  }

  if (!canRead) return <p>Permission INVENTAIRE_READ requise.</p>;

  return (
    <section className="crud-page inventaire-page">
      {canCreate && (
        <form className="crud-form inventaire-form" onSubmit={handleCreate}>
          <h3>Créer un inventaire</h3>
          <label>
            Date inventaire
            <input type="date" value={form.dateInventaire} onChange={(event) => updateField("dateInventaire", event.target.value)} required />
          </label>
          <label className="span-2">
            Commentaire
            <input value={form.commentaire} onChange={(event) => updateField("commentaire", event.target.value)} />
          </label>
          <div className="form-actions">
            <button type="submit" disabled={loading}>Créer l'inventaire</button>
          </div>
        </form>
      )}

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}
      {loading && <p>Chargement...</p>}

      <table>
        <thead>
          <tr>
            <th>Date</th>
            <th>Statut</th>
            <th>Lignes</th>
            <th>Écarts</th>
            <th>Écarts appliqués</th>
            <th>Créé le</th>
            <th>Créé par</th>
            <th>Validé le</th>
            <th>Validé par</th>
            <th>Écarts appliqués le</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {inventaires.map((inventaire) => (
            <tr key={inventaire.id}>
              <td>{formatDateFr(inventaire.dateInventaire)}</td>
              <td>{formatStatut(inventaire.statut)}</td>
              <td>{inventaire.totalLignes || 0}</td>
              <td>{formatNumber(inventaire.totalEcarts)}</td>
              <td>{inventaire.ecartsAppliques ? "Écarts appliqués" : "-"}</td>
              <td>{formatDateFr(inventaire.createdAt) || "-"}</td>
              <td>{[inventaire.agentPrenom, inventaire.agentNom].filter(Boolean).join(" ") || "-"}</td>
              <td>{formatDateFr(inventaire.validatedAt) || "-"}</td>
              <td>{inventaire.validatedByNom || "-"}</td>
              <td>{formatDateFr(inventaire.ecartsAppliquesAt) || "-"}</td>
              <td className="row-actions">
                <button type="button" onClick={() => loadLignes(inventaire)}>Voir lignes</button>
                <button type="button" className="secondary" onClick={() => handleExport(inventaire)}>Exporter CSV</button>
                {canValidate && inventaire.statut === "EN_COURS" && <button type="button" onClick={() => handleValidate(inventaire)}>Valider</button>}
                {canApplyEcarts && inventaire.statut === "VALIDE" && !inventaire.ecartsAppliques && <button type="button" onClick={() => handleApplyEcarts(inventaire)}>Appliquer les écarts</button>}
              </td>
            </tr>
          ))}
          {inventaires.length === 0 && (
            <tr><td colSpan="11">Aucun inventaire trouvé</td></tr>
          )}
        </tbody>
      </table>

      {selectedInventaire && (
        <section className="history-section">
          <h3>Lignes inventaire - {formatDateFr(selectedInventaire.dateInventaire)}</h3>
          {selectedInventaire.statut === "VALIDE" && canUpdate && (
            <div className="correction-actions">
              <button type="button" className="correction-button" onClick={() => setShowCorrectionForm((current) => !current)}>
                Demander une correction
              </button>
            </div>
          )}
          {showCorrectionForm && (
            <form className="crud-form inventaire-form" onSubmit={handleCreateCorrection}>
              <h3>Correction d'inventaire</h3>
              <label className="span-2">
                Motif de correction
                <input value={correctionForm.motif} onChange={(event) => setCorrectionForm((current) => ({ ...current, motif: event.target.value }))} required />
              </label>
              <label>
                Type correction
                <input value={correctionForm.typeCorrection} onChange={(event) => setCorrectionForm((current) => ({ ...current, typeCorrection: event.target.value }))} />
              </label>
              <label>
                Priorité
                <select value={correctionForm.priorite} onChange={(event) => setCorrectionForm((current) => ({ ...current, priorite: event.target.value }))}>
                  <option value="NORMALE">Normale</option>
                  <option value="HAUTE">Haute</option>
                </select>
              </label>
              <div className="form-actions">
                <button type="submit">Soumettre la correction</button>
              </div>
            </form>
          )}
          <form className="search-panel" onSubmit={handleImport}>
            <label>
              Recherche article
              <input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Rechercher un article..." />
            </label>
            {selectedInventaire.statut === "EN_COURS" && canUpdate && (
              <>
                <label>
                  Importer CSV
                  <input type="file" accept=".csv,text/csv" onChange={(event) => setImportFile(event.target.files?.[0] || null)} />
                </label>
                <button type="submit" disabled={!importFile}>Importer CSV</button>
              </>
            )}
          </form>

          {importResult && (
            <div className="session-agent">
              <strong>Résultat import CSV</strong>
              <span>Total lignes lues : {importResult.totalLignesLues}</span>
              <span>Total lignes importées : {importResult.totalLignesImportees}</span>
              <span>Total erreurs : {importResult.totalErreurs}</span>
              <span>Total écarts : {formatNumber(importResult.totalEcarts)}</span>
              {importResult.erreurs?.map((erreur) => <span key={erreur}>{erreur}</span>)}
            </div>
          )}

          <table>
            <thead>
              <tr>
                <th>Article</th>
                <th>Marque</th>
                <th>Catégorie</th>
                <th>Quantité théorique</th>
                <th>Quantité physique</th>
                <th>Écart</th>
                {showCorrectionForm && <th>Corriger</th>}
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {filteredLignes.map((ligne) => (
                <tr key={ligne.id}>
                  <td><strong>{ligne.articleNomAffichage || ligne.articleNom}</strong><small>{ligne.articleCode}</small></td>
                  <td>{ligne.marque || "-"}</td>
                  <td>{ligne.categorieLibelle || "-"}</td>
                  <td>{formatNumber(ligne.quantiteTheorique)}</td>
                  <td>
                    {selectedInventaire.statut === "EN_COURS" && canUpdate ? (
                      <input type="number" min="0" step="any" value={ligneEdits[ligne.id] ?? ""} onChange={(event) => setLigneEdits((current) => ({ ...current, [ligne.id]: event.target.value }))} />
                    ) : formatNumber(ligne.quantitePhysique)}
                  </td>
                  <td>{formatNumber(ligne.ecart)}</td>
                  {showCorrectionForm && (
                    <td className="correction-check-cell">
                      <label className="checkbox-row">
                        <input type="checkbox" checked={Boolean(correctionLines[ligne.id])} onChange={(event) => updateCorrectionLine(ligne, event.target.checked)} />
                        Corriger
                      </label>
                    </td>
                  )}
                  <td className="row-actions">
                    {selectedInventaire.statut === "EN_COURS" && canUpdate && <button type="button" onClick={() => handleUpdateLigne(ligne)}>Enregistrer</button>}
                  </td>
                </tr>
              ))}
          </tbody>
          </table>
          {showCorrectionForm && Object.keys(correctionLines).length > 0 && (
            <section className="selected-correction-lines">
              <h3>Lignes sélectionnées pour correction</h3>
              <table>
                <thead>
                  <tr>
                    <th>Article</th>
                    <th>Qté théorique</th>
                    <th>Qté actuelle</th>
                    <th>Nouvelle qté physique</th>
                    <th>Commentaire</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {Object.entries(correctionLines).map(([ligneId, ligne]) => (
                    <tr key={ligneId}>
                      <td>
                        <strong>{ligne.articleNomAffichage || "-"}</strong>
                        <small>{ligne.articleCode || "-"}</small>
                      </td>
                      <td>{formatNumber(ligne.quantiteTheorique)}</td>
                      <td>{formatNumber(ligne.quantitePhysiqueActuelle)}</td>
                      <td>
                        <input
                          className="correction-quantity-input"
                          type="number"
                          min="0"
                          step="any"
                          placeholder="Nouvelle quantité physique"
                          value={ligne.quantitePhysiqueApres}
                          onChange={(event) => setCorrectionLines((current) => ({
                            ...current,
                            [ligneId]: { ...current[ligneId], quantitePhysiqueApres: event.target.value }
                          }))}
                        />
                      </td>
                      <td>
                        <input
                          className="correction-comment-input"
                          value={ligne.commentaire}
                          onChange={(event) => setCorrectionLines((current) => ({
                            ...current,
                            [ligneId]: { ...current[ligneId], commentaire: event.target.value }
                          }))}
                          placeholder="Commentaire"
                        />
                      </td>
                      <td>
                        <button
                          type="button"
                          className="secondary correction-remove-button"
                          onClick={() => setCorrectionLines((current) => {
                            const next = { ...current };
                            delete next[ligneId];
                            return next;
                          })}
                        >
                          Retirer
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </section>
          )}
        </section>
      )}
    </section>
  );
}

function formatStatut(statut) {
  if (statut === "EN_COURS") return "Inventaire en cours";
  if (statut === "VALIDE") return "Inventaire validé";
  return statut || "-";
}

function formatDateFr(value) {
  if (!value) return "";
  const text = String(value);

  if (/^\d{4}-\d{2}-\d{2}$/.test(text)) {
    const [year, month, day] = text.split("-");
    return `${day}-${month}-${year}`;
  }

  const date = new Date(text);
  if (Number.isNaN(date.getTime())) return text;

  const day = String(date.getDate()).padStart(2, "0");
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const year = date.getFullYear();
  return `${day}-${month}-${year}`;
}

function ligneMatchesSearch(ligne, search) {
  return [ligne.articleCode, ligne.articleNom, ligne.articleNomAffichage, ligne.marque, ligne.categorieLibelle]
    .some((value) => normalizeSearch(value).includes(search));
}

function normalizeSearch(value) {
  return (value || "").trim().toLowerCase();
}

function normalizeOptionalText(value) {
  return value === null || value === undefined || value.trim() === "" ? null : value.trim();
}

function toInputValue(value) {
  return value === null || value === undefined ? "" : String(value);
}

function formatNumber(value) {
  if (value === null || value === undefined || value === "") return "-";
  return Number(value).toLocaleString("fr-FR");
}
