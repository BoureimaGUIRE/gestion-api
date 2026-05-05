import { useEffect, useMemo, useState } from "react";
import { apiClient } from "./apiClient";

const EMPTY_FORM = {
  partenaireId: "",
  modePaiement: "ESPECES",
  montantPaye: "",
  remise: "",
  commentaire: "",
  referencePaiement: "",
  commentairePaiement: ""
};

const EMPTY_LINE = { quantite: "", remiseLigne: "", commentaire: "" };

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

export default function VentePage({ auth }) {
  const [ventes, setVentes] = useState([]);
  const [articles, setArticles] = useState([]);
  const [clients, setClients] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [lineForm, setLineForm] = useState(EMPTY_LINE);
  const [panier, setPanier] = useState([]);
  const [selectedArticle, setSelectedArticle] = useState(null);
  const [articleSearch, setArticleSearch] = useState("");
  const [showSuggestions, setShowSuggestions] = useState(false);
  const [editing, setEditing] = useState(null);
  const [selectedVente, setSelectedVente] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const canRead = hasPermission(auth, "VENTE_READ");
  const canCreate = hasPermission(auth, "VENTE_CREATE");
  const canValidate = hasPermission(auth, "VENTE_VALIDATE");
  const canCancel = hasPermission(auth, "VENTE_CANCEL");
  const normalizedArticleSearch = normalizeSearch(articleSearch);
  const articleSuggestions = useMemo(
    () => normalizedArticleSearch && showSuggestions
      ? articles.filter((article) => articleMatchesSearch(article, normalizedArticleSearch)).slice(0, 8)
      : [],
    [articles, normalizedArticleSearch, showSuggestions]
  );
  const totals = useMemo(() => calculateTotals(panier, form.remise, form.montantPaye), [panier, form.remise, form.montantPaye]);

  async function loadData() {
    if (!canRead) return;
    setLoading(true);
    setError("");
    try {
      const [ventesResponse, articlesResponse, clientsResponse] = await Promise.all([
        apiClient.getVentes(),
        apiClient.getVenteArticlesDisponibles(),
        apiClient.getVenteClients()
      ]);
      setVentes(ventesResponse);
      setArticles(articlesResponse);
      setClients(clientsResponse);
    } catch (err) {
      console.error("Erreur lors du chargement des ventes", err);
      setError("Erreur lors du chargement des ventes");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, [canRead]);

  function updateForm(name, value) {
    setForm((current) => ({ ...current, [name]: value }));
  }

  function updateArticleSearch(value) {
    setArticleSearch(value);
    setShowSuggestions(Boolean(value.trim()));
    if (selectedArticle && value !== getArticleLabel(selectedArticle)) {
      setSelectedArticle(null);
    }
  }

  function selectArticle(article) {
    setSelectedArticle(article);
    setArticleSearch(getArticleLabel(article));
    setShowSuggestions(false);
  }

  function addArticle() {
    setError("");
    setSuccess("");
    if (!selectedArticle) {
      setError("Veuillez sélectionner un article");
      return;
    }
    if (!isValidPositive(lineForm.quantite)) {
      setError("La quantité doit être supérieure à 0");
      return;
    }
    if (Number(lineForm.quantite) > Number(selectedArticle.stockDisponible)) {
      setError("Stock insuffisant");
      return;
    }
    if (!selectedArticle.prixVente) {
      setError("Aucun prix courant trouvé pour cet article");
      return;
    }
    if (panier.some((ligne) => Number(ligne.articleId) === Number(selectedArticle.articleId))) {
      setError("Cet article est déjà ajouté");
      return;
    }

    const remiseLigne = Number(lineForm.remiseLigne || 0);
    const montantLigne = Number(lineForm.quantite) * Number(selectedArticle.prixVente) - remiseLigne;
    if (montantLigne < 0) {
      setError("La remise ligne ne peut pas dépasser le montant de la ligne");
      return;
    }

    setPanier((current) => [...current, {
      articleId: selectedArticle.articleId,
      articleCode: selectedArticle.articleCode,
      articleNomAffichage: selectedArticle.articleNomAffichage || selectedArticle.articleNom,
      marque: selectedArticle.marque,
      categorieLibelle: selectedArticle.categorieLibelle,
      stockDisponible: selectedArticle.stockDisponible,
      prixUnitaire: selectedArticle.prixVente,
      quantite: lineForm.quantite,
      remiseLigne: String(remiseLigne),
      montantLigne,
      commentaire: lineForm.commentaire
    }]);
    setSelectedArticle(null);
    setArticleSearch("");
    setLineForm(EMPTY_LINE);
  }

  function removeArticle(articleId) {
    setPanier((current) => current.filter((ligne) => Number(ligne.articleId) !== Number(articleId)));
  }

  function validateForm() {
    if (panier.length === 0) return "Veuillez ajouter au moins un article";
    if (form.modePaiement === "CREDIT" && !form.partenaireId) return "Veuillez sélectionner un client pour une vente à crédit";
    if (form.modePaiement !== "CREDIT" && !isValidPositiveOrZero(form.montantPaye)) return "Montant payé obligatoire";
    if (form.modePaiement !== "CREDIT" && Number(form.montantPaye) < totals.montantTotal) return "Le montant payé doit couvrir le montant total";
    return "";
  }

  function buildPayload() {
    return {
      partenaireId: form.partenaireId ? Number(form.partenaireId) : null,
      modePaiement: form.modePaiement,
      montantPaye: Number(form.montantPaye || 0),
      remise: Number(form.remise || 0),
      commentaire: normalizeOptionalText(form.commentaire),
      referencePaiement: normalizeOptionalText(form.referencePaiement),
      commentairePaiement: normalizeOptionalText(form.commentairePaiement),
      lignes: panier.map((ligne) => ({
        articleId: Number(ligne.articleId),
        quantite: Number(ligne.quantite),
        remiseLigne: Number(ligne.remiseLigne || 0),
        commentaire: normalizeOptionalText(ligne.commentaire)
      }))
    };
  }

  async function saveDraft() {
    const validationMessage = validateForm();
    if (validationMessage) {
      setError(validationMessage);
      setSuccess("");
      return null;
    }
    setLoading(true);
    setError("");
    setSuccess("");
    try {
      const response = editing
        ? await apiClient.updateVente(editing.id, buildPayload())
        : await apiClient.createVente(buildPayload());
      setEditing(response);
      setSuccess("Vente créée avec succès");
      await loadData();
      return response;
    } catch (err) {
      setError(err.message || "Erreur lors de la création de la vente");
      return null;
    } finally {
      setLoading(false);
    }
  }

  async function handleSave(event) {
    event.preventDefault();
    await saveDraft();
  }

  async function handleValidate() {
    const draft = editing || await saveDraft();
    if (!draft) return;
    if (!window.confirm("Voulez-vous valider cette vente ? Cette action modifiera le stock.")) return;
    setLoading(true);
    setError("");
    setSuccess("");
    try {
      await apiClient.validateVente(draft.id, {
        modePaiement: form.modePaiement,
        montantPaye: Number(form.montantPaye || 0),
        referencePaiement: normalizeOptionalText(form.referencePaiement),
        commentairePaiement: normalizeOptionalText(form.commentairePaiement)
      });
      resetForm();
      setSuccess("Vente validée avec succès");
      await loadData();
    } catch (err) {
      setError(err.message || "Erreur lors de la validation de la vente");
    } finally {
      setLoading(false);
    }
  }

  async function handleCancel(vente = editing) {
    if (!vente || !window.confirm("Annuler ce brouillon de vente ?")) return;
    setLoading(true);
    setError("");
    setSuccess("");
    try {
      await apiClient.cancelVente(vente.id, { commentaire: "Annulation depuis la caisse" });
      if (editing?.id === vente.id) resetForm();
      setSuccess("Vente annulée avec succès");
      await loadData();
    } catch (err) {
      setError(err.message || "Erreur lors de l'annulation de la vente");
    } finally {
      setLoading(false);
    }
  }

  async function openVente(vente) {
    setLoading(true);
    setError("");
    try {
      const detail = await apiClient.getVente(vente.id);
      setSelectedVente(detail);
      if (detail.statut === "BROUILLON") {
        setEditing(detail);
        setForm({
          partenaireId: detail.partenaireId ? String(detail.partenaireId) : "",
          modePaiement: detail.modePaiement || "ESPECES",
          montantPaye: String(detail.montantPaye || ""),
          remise: String(detail.remise || ""),
          commentaire: detail.commentaire || "",
          referencePaiement: "",
          commentairePaiement: ""
        });
        setPanier((detail.lignes || []).map((ligne) => ({
          articleId: ligne.articleId,
          articleCode: ligne.articleCode,
          articleNomAffichage: ligne.articleNomAffichage || ligne.articleNom,
          marque: ligne.marque,
          categorieLibelle: ligne.categorieLibelle,
          stockDisponible: ligne.stockDisponible,
          prixUnitaire: ligne.prixUnitaire,
          quantite: String(ligne.quantite),
          remiseLigne: String(ligne.remiseLigne || 0),
          montantLigne: Number(ligne.montantLigne || 0),
          commentaire: ligne.commentaire || ""
        })));
      }
    } catch (err) {
      setError(err.message || "Erreur lors du chargement de la vente");
    } finally {
      setLoading(false);
    }
  }

  function resetForm() {
    setEditing(null);
    setSelectedVente(null);
    setForm(EMPTY_FORM);
    setLineForm(EMPTY_LINE);
    setPanier([]);
    setSelectedArticle(null);
    setArticleSearch("");
  }

  if (!canRead) return <p>Permission VENTE_READ requise.</p>;

  return (
    <section className="crud-page vente-page">
      {canCreate && (
        <form className="crud-form vente-form" onSubmit={handleSave}>
          <h3>{editing ? `Vente ${editing.codeVente}` : "Nouvelle vente"}</h3>
          <label>
            Client
            <select value={form.partenaireId} onChange={(event) => updateForm("partenaireId", event.target.value)}>
              <option value="">Client comptoir</option>
              {clients.map((client) => <option key={client.id} value={client.id}>{client.codePartenaire} - {client.nom}</option>)}
            </select>
          </label>
          <label>
            Mode de paiement
            <select value={form.modePaiement} onChange={(event) => updateForm("modePaiement", event.target.value)}>
              <option value="ESPECES">Espèces</option>
              <option value="MOBILE_MONEY">Mobile money</option>
              <option value="CHEQUE">Chèque</option>
              <option value="VIREMENT">Virement</option>
              <option value="CREDIT">Crédit</option>
            </select>
          </label>
          <label><span>Référence paiement</span><input value={form.referencePaiement} onChange={(event) => updateForm("referencePaiement", event.target.value)} /></label>
          <label><span>Commentaire</span><input value={form.commentaire} onChange={(event) => updateForm("commentaire", event.target.value)} /></label>

          <div className="span-2 article-autocomplete" onBlur={(event) => !event.currentTarget.contains(event.relatedTarget) && setShowSuggestions(false)}>
            <label>
              Recherche article
              <input placeholder="Rechercher un article à vendre..." value={articleSearch} onChange={(event) => updateArticleSearch(event.target.value)} onFocus={() => setShowSuggestions(Boolean(articleSearch.trim()))} />
            </label>
            {showSuggestions && articleSearch.trim() && (
              <div className="suggestions article-suggestions">
                {articleSuggestions.length > 0 ? articleSuggestions.map((article) => (
                  <button key={article.articleId} type="button" onMouseDown={(event) => event.preventDefault()} onClick={() => selectArticle(article)}>
                    <strong>{getArticleLabel(article)}</strong>
                    <small>Marque : {article.marque || "-"} | Catégorie : {article.categorieLibelle || "-"} | Stock : {formatNumber(article.stockDisponible)} | Prix : {formatMoney(article.prixVente)}</small>
                  </button>
                )) : <div className="suggestion-empty">Aucun article trouvé</div>}
              </div>
            )}
          </div>
          <label><span>Quantité</span><input type="number" min="0.001" step="any" value={lineForm.quantite} onChange={(event) => setLineForm((current) => ({ ...current, quantite: event.target.value }))} /></label>
          <label><span>Remise ligne</span><input type="number" min="0" step="any" value={lineForm.remiseLigne} onChange={(event) => setLineForm((current) => ({ ...current, remiseLigne: event.target.value }))} /></label>
          <div className="form-actions"><button type="button" className="secondary" onClick={addArticle}>Ajouter article</button></div>

          {panier.length > 0 && (
            <section className="selected-correction-lines vente-cart">
              <h3>Panier</h3>
              <table>
                <thead><tr><th>Article</th><th>Stock disponible</th><th>Quantité</th><th>Prix unitaire</th><th>Remise</th><th>Montant</th><th>Action</th></tr></thead>
                <tbody>{panier.map((ligne) => (
                  <tr key={ligne.articleId}>
                    <td><strong>{ligne.articleNomAffichage}</strong><small>{ligne.articleCode}</small></td>
                    <td>{formatNumber(ligne.stockDisponible)}</td>
                    <td>{formatNumber(ligne.quantite)}</td>
                    <td>{formatMoney(ligne.prixUnitaire)}</td>
                    <td>{formatMoney(ligne.remiseLigne)}</td>
                    <td>{formatMoney(ligne.montantLigne)}</td>
                    <td><button type="button" className="secondary" onClick={() => removeArticle(ligne.articleId)}>Retirer</button></td>
                  </tr>
                ))}</tbody>
              </table>
            </section>
          )}

          <section className="session-agent vente-totals">
            <span>Sous-total : {formatMoney(totals.sousTotal)}</span>
            <label>Remise globale<input type="number" min="0" step="any" value={form.remise} onChange={(event) => updateForm("remise", event.target.value)} /></label>
            <strong>Montant total : {formatMoney(totals.montantTotal)}</strong>
            <label>Montant payé<input type="number" min="0" step="any" value={form.montantPaye} onChange={(event) => updateForm("montantPaye", event.target.value)} /></label>
            <strong>Reste à payer : {formatMoney(totals.reste)}</strong>
          </section>

          <div className="form-actions vente-actions">
            {editing && <button type="button" className="secondary" onClick={resetForm}>Nouvelle vente</button>}
            <button type="submit" disabled={loading}>Enregistrer brouillon</button>
            {canValidate && <button type="button" onClick={handleValidate} disabled={loading}>Valider vente</button>}
            {editing && canCancel && <button type="button" className="danger" onClick={() => handleCancel()} disabled={loading}>Annuler brouillon</button>}
          </div>
        </form>
      )}

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}
      {loading && <p>Chargement...</p>}

      <table>
        <thead><tr><th>Code</th><th>Date</th><th>Client</th><th>Mode paiement</th><th>Montant total</th><th>Montant payé</th><th>Reste</th><th>Statut</th><th>Créé par</th><th>Actions</th></tr></thead>
        <tbody>
          {ventes.map((vente) => (
            <tr key={vente.id}>
              <td>{vente.codeVente}</td>
              <td>{formatDateTimeFr(vente.dateVente)}</td>
              <td>{vente.partenaireNom || "Client comptoir"}</td>
              <td>{vente.modePaiementLibelle || formatModePaiement(vente.modePaiement)}</td>
              <td>{formatMoney(vente.montantTotal)}</td>
              <td>{formatMoney(vente.montantPaye)}</td>
              <td>{formatMoney(vente.montantRestant)}</td>
              <td><span className={getStatusClass(vente.statut)}>{vente.statutLibelle || formatStatut(vente.statut)}</span></td>
              <td>{vente.agentPrenom} {vente.agentNom}</td>
              <td className="row-actions">
                <button type="button" className="secondary" onClick={() => openVente(vente)}>{vente.statut === "BROUILLON" ? "Modifier" : "Voir"}</button>
                {vente.statut === "BROUILLON" && canCancel && <button type="button" className="danger" onClick={() => handleCancel(vente)}>Annuler</button>}
              </td>
            </tr>
          ))}
          {ventes.length === 0 && <tr><td colSpan="10">Aucune vente trouvée</td></tr>}
        </tbody>
      </table>

      {selectedVente && selectedVente.statut !== "BROUILLON" && (
        <section className="history-section">
          <h3>Détail vente {selectedVente.codeVente}</h3>
          <table>
            <thead><tr><th>Article</th><th>Quantité</th><th>Prix</th><th>Remise</th><th>Montant</th></tr></thead>
            <tbody>{selectedVente.lignes?.map((ligne) => (
              <tr key={ligne.id}><td>{ligne.articleNomAffichage || ligne.articleNom}</td><td>{formatNumber(ligne.quantite)}</td><td>{formatMoney(ligne.prixUnitaire)}</td><td>{formatMoney(ligne.remiseLigne)}</td><td>{formatMoney(ligne.montantLigne)}</td></tr>
            ))}</tbody>
          </table>
        </section>
      )}
    </section>
  );
}

function articleMatchesSearch(article, search) {
  return [article.articleCode, article.articleNom, article.articleNomAffichage, article.marque, article.categorieLibelle]
    .some((value) => normalizeSearch(value).includes(search));
}

function getArticleLabel(article) {
  return `${article.articleCode || "-"} - ${article.articleNomAffichage || article.articleNom || ""}`;
}

function calculateTotals(panier, remise, montantPaye) {
  const sousTotal = panier.reduce((sum, ligne) => sum + Number(ligne.montantLigne || 0), 0);
  const montantTotal = Math.max(0, sousTotal - Number(remise || 0));
  return { sousTotal, montantTotal, reste: Math.max(0, montantTotal - Number(montantPaye || 0)) };
}

function isValidPositive(value) {
  return value !== "" && !Number.isNaN(Number(value)) && Number(value) > 0;
}

function isValidPositiveOrZero(value) {
  return value !== "" && !Number.isNaN(Number(value)) && Number(value) >= 0;
}

function normalizeSearch(value) {
  return (value || "").trim().toLowerCase();
}

function normalizeOptionalText(value) {
  return value === null || value === undefined || value.trim() === "" ? null : value.trim();
}

function formatNumber(value) {
  if (value === null || value === undefined || value === "") return "-";
  return Number(value).toLocaleString("fr-FR");
}

function formatMoney(value) {
  if (value === null || value === undefined || value === "") return "-";
  return `${Number(value).toLocaleString("fr-FR")} F CFA`;
}

function formatDateTimeFr(value) {
  if (!value) return "-";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  const day = String(date.getDate()).padStart(2, "0");
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const year = date.getFullYear();
  const hours = String(date.getHours()).padStart(2, "0");
  const minutes = String(date.getMinutes()).padStart(2, "0");
  return `${day}-${month}-${year} ${hours}:${minutes}`;
}

function formatStatut(statut) {
  if (statut === "BROUILLON") return "Brouillon";
  if (statut === "VALIDEE") return "Validée";
  if (statut === "ANNULEE") return "Annulée";
  return statut || "-";
}

function formatModePaiement(mode) {
  if (mode === "ESPECES") return "Espèces";
  if (mode === "MOBILE_MONEY") return "Mobile money";
  if (mode === "CHEQUE") return "Chèque";
  if (mode === "VIREMENT") return "Virement";
  if (mode === "CREDIT") return "Crédit";
  return mode || "-";
}

function getStatusClass(statut) {
  if (statut === "VALIDEE") return "status-badge status-normal";
  if (statut === "ANNULEE") return "status-badge status-warning";
  return "status-badge status-muted";
}
