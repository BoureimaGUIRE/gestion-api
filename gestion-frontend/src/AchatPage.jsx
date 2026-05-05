import { useEffect, useMemo, useState } from "react";
import { apiClient } from "./apiClient";

const EMPTY_FORM = {
  fournisseurId: "",
  modePaiement: "ESPECES",
  montantPaye: "",
  remise: "",
  commentaire: "",
  referencePaiement: "",
  commentairePaiement: ""
};

const EMPTY_LINE = { quantite: "", prixUnitaire: "", remiseLigne: "", commentaire: "" };

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

export default function AchatPage({ auth }) {
  const [achats, setAchats] = useState([]);
  const [articles, setArticles] = useState([]);
  const [fournisseurs, setFournisseurs] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [lineForm, setLineForm] = useState(EMPTY_LINE);
  const [panier, setPanier] = useState([]);
  const [selectedArticle, setSelectedArticle] = useState(null);
  const [articleSearch, setArticleSearch] = useState("");
  const [showSuggestions, setShowSuggestions] = useState(false);
  const [editing, setEditing] = useState(null);
  const [selectedAchat, setSelectedAchat] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const canRead = hasPermission(auth, "ACHAT_READ");
  const canCreate = hasPermission(auth, "ACHAT_CREATE");
  const canValidate = hasPermission(auth, "ACHAT_VALIDATE");
  const canCancel = hasPermission(auth, "ACHAT_CANCEL");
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
      const [achatsResponse, articlesResponse, fournisseursResponse] = await Promise.all([
        apiClient.getAchats(),
        apiClient.getAchatArticles(),
        apiClient.getAchatFournisseurs()
      ]);
      setAchats(achatsResponse);
      setArticles(articlesResponse);
      setFournisseurs(fournisseursResponse);
    } catch (err) {
      console.error("Erreur lors du chargement des achats", err);
      setError("Erreur lors du chargement des achats");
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
    if (lineForm.prixUnitaire === "" || Number.isNaN(Number(lineForm.prixUnitaire)) || Number(lineForm.prixUnitaire) < 0) {
      setError("Le prix unitaire doit être positif ou égal à 0");
      return;
    }
    if (panier.some((ligne) => Number(ligne.articleId) === Number(selectedArticle.articleId))) {
      setError("Cet article est déjà ajouté");
      return;
    }
    const remiseLigne = Number(lineForm.remiseLigne || 0);
    const montantLigne = Number(lineForm.quantite) * Number(lineForm.prixUnitaire) - remiseLigne;
    if (montantLigne < 0) {
      setError("Une ligne d'achat ne peut pas avoir un montant négatif");
      return;
    }

    setPanier((current) => [...current, {
      articleId: selectedArticle.articleId,
      articleCode: selectedArticle.articleCode,
      articleNomAffichage: selectedArticle.articleNomAffichage || selectedArticle.articleNom,
      marque: selectedArticle.marque,
      categorieLibelle: selectedArticle.categorieLibelle,
      quantite: lineForm.quantite,
      prixUnitaire: lineForm.prixUnitaire,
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
    if (!form.fournisseurId) return "Veuillez sélectionner un fournisseur";
    if (panier.length === 0) return "Veuillez ajouter au moins un article";
    if (form.modePaiement !== "CREDIT" && !isValidPositiveOrZero(form.montantPaye)) return "Montant payé obligatoire";
    if (form.modePaiement !== "CREDIT" && Number(form.montantPaye) < totals.montantTotal) return "Le montant payé doit couvrir le montant total";
    return "";
  }

  function buildPayload() {
    return {
      fournisseurId: Number(form.fournisseurId),
      modePaiement: form.modePaiement,
      montantPaye: Number(form.montantPaye || 0),
      remise: Number(form.remise || 0),
      commentaire: normalizeOptionalText(form.commentaire),
      referencePaiement: normalizeOptionalText(form.referencePaiement),
      commentairePaiement: normalizeOptionalText(form.commentairePaiement),
      lignes: panier.map((ligne) => ({
        articleId: Number(ligne.articleId),
        quantite: Number(ligne.quantite),
        prixUnitaire: Number(ligne.prixUnitaire),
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
        ? await apiClient.updateAchat(editing.id, buildPayload())
        : await apiClient.createAchat(buildPayload());
      setEditing(response);
      setSuccess("Achat créé avec succès");
      await loadData();
      return response;
    } catch (err) {
      setError(err.message || "Erreur lors de la création de l'achat");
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
    if (!window.confirm("Voulez-vous valider cet achat ? Cette action augmentera le stock.")) return;
    setLoading(true);
    setError("");
    setSuccess("");
    try {
      await apiClient.validateAchat(draft.id, {
        modePaiement: form.modePaiement,
        montantPaye: Number(form.montantPaye || 0),
        referencePaiement: normalizeOptionalText(form.referencePaiement),
        commentairePaiement: normalizeOptionalText(form.commentairePaiement)
      });
      resetForm();
      setSuccess("Achat validé avec succès");
      await loadData();
    } catch (err) {
      setError(err.message || "Erreur lors de la validation de l'achat");
    } finally {
      setLoading(false);
    }
  }

  async function handleCancel(achat = editing) {
    if (!achat || !window.confirm("Annuler ce brouillon d'achat ?")) return;
    setLoading(true);
    setError("");
    setSuccess("");
    try {
      await apiClient.cancelAchat(achat.id, { commentaire: "Annulation depuis le module achats" });
      if (editing?.id === achat.id) resetForm();
      setSuccess("Achat annulé avec succès");
      await loadData();
    } catch (err) {
      setError(err.message || "Erreur lors de l'annulation de l'achat");
    } finally {
      setLoading(false);
    }
  }

  async function openAchat(achat) {
    setLoading(true);
    setError("");
    try {
      const detail = await apiClient.getAchat(achat.id);
      setSelectedAchat(detail);
      if (detail.statut === "BROUILLON") {
        setEditing(detail);
        setForm({
          fournisseurId: detail.fournisseurId ? String(detail.fournisseurId) : "",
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
          quantite: String(ligne.quantite),
          prixUnitaire: String(ligne.prixUnitaire),
          remiseLigne: String(ligne.remiseLigne || 0),
          montantLigne: Number(ligne.montantLigne || 0),
          commentaire: ligne.commentaire || ""
        })));
      }
    } catch (err) {
      setError(err.message || "Erreur lors du chargement de l'achat");
    } finally {
      setLoading(false);
    }
  }

  function resetForm() {
    setEditing(null);
    setSelectedAchat(null);
    setForm(EMPTY_FORM);
    setLineForm(EMPTY_LINE);
    setPanier([]);
    setSelectedArticle(null);
    setArticleSearch("");
  }

  if (!canRead) return <p>Permission ACHAT_READ requise.</p>;

  return (
    <section className="crud-page achat-page">
      {canCreate && (
        <form className="crud-form achat-form" onSubmit={handleSave}>
          <h3>{editing ? `Achat ${editing.codeAchat}` : "Nouvel achat"}</h3>
          <label>
            Fournisseur
            <select value={form.fournisseurId} onChange={(event) => updateForm("fournisseurId", event.target.value)} required>
              <option value="">Sélectionner un fournisseur</option>
              {fournisseurs.map((fournisseur) => <option key={fournisseur.id} value={fournisseur.id}>{fournisseur.codePartenaire} - {fournisseur.nom}</option>)}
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
              <input placeholder="Rechercher un article à acheter..." value={articleSearch} onChange={(event) => updateArticleSearch(event.target.value)} onFocus={() => setShowSuggestions(Boolean(articleSearch.trim()))} />
            </label>
            {showSuggestions && articleSearch.trim() && (
              <div className="suggestions article-suggestions">
                {articleSuggestions.length > 0 ? articleSuggestions.map((article) => (
                  <button key={article.articleId} type="button" onMouseDown={(event) => event.preventDefault()} onClick={() => selectArticle(article)}>
                    <strong>{getArticleLabel(article)}</strong>
                    <small>Marque : {article.marque || "-"} | Catégorie : {article.categorieLibelle || "-"}</small>
                  </button>
                )) : <div className="suggestion-empty">Aucun article trouvé</div>}
              </div>
            )}
          </div>
          <label><span>Quantité</span><input type="number" min="0.001" step="any" value={lineForm.quantite} onChange={(event) => setLineForm((current) => ({ ...current, quantite: event.target.value }))} /></label>
          <label><span>Prix unitaire d'achat</span><input type="number" min="0" step="any" value={lineForm.prixUnitaire} onChange={(event) => setLineForm((current) => ({ ...current, prixUnitaire: event.target.value }))} /></label>
          <label><span>Remise ligne</span><input type="number" min="0" step="any" value={lineForm.remiseLigne} onChange={(event) => setLineForm((current) => ({ ...current, remiseLigne: event.target.value }))} /></label>
          <div className="form-actions"><button type="button" className="secondary" onClick={addArticle}>Ajouter article</button></div>

          {panier.length > 0 && (
            <section className="selected-correction-lines achat-cart">
              <h3>Panier achat</h3>
              <table>
                <thead><tr><th>Article</th><th>Quantité</th><th>Prix unitaire d'achat</th><th>Remise</th><th>Montant</th><th>Action</th></tr></thead>
                <tbody>{panier.map((ligne) => (
                  <tr key={ligne.articleId}>
                    <td><strong>{ligne.articleNomAffichage}</strong><small>{ligne.articleCode}</small></td>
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

          <section className="session-agent achat-totals">
            <span>Sous-total : {formatMoney(totals.sousTotal)}</span>
            <label>Remise globale<input type="number" min="0" step="any" value={form.remise} onChange={(event) => updateForm("remise", event.target.value)} /></label>
            <strong>Montant total : {formatMoney(totals.montantTotal)}</strong>
            <label>Montant payé<input type="number" min="0" step="any" value={form.montantPaye} onChange={(event) => updateForm("montantPaye", event.target.value)} /></label>
            <strong>Reste à payer : {formatMoney(totals.reste)}</strong>
          </section>

          <div className="form-actions achat-actions">
            {editing && <button type="button" className="secondary" onClick={resetForm}>Nouvel achat</button>}
            <button type="submit" disabled={loading}>Enregistrer brouillon</button>
            {canValidate && <button type="button" onClick={handleValidate} disabled={loading}>Valider achat</button>}
            {editing && canCancel && <button type="button" className="danger" onClick={() => handleCancel()} disabled={loading}>Annuler brouillon</button>}
          </div>
        </form>
      )}

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}
      {loading && <p>Chargement...</p>}

      <table>
        <thead><tr><th>Code</th><th>Date</th><th>Fournisseur</th><th>Mode paiement</th><th>Montant total</th><th>Montant payé</th><th>Reste</th><th>Statut</th><th>Créé par</th><th>Actions</th></tr></thead>
        <tbody>
          {achats.map((achat) => (
            <tr key={achat.id}>
              <td>{achat.codeAchat}</td>
              <td>{formatDateTimeFr(achat.dateAchat)}</td>
              <td>{achat.fournisseurNom || "-"}</td>
              <td>{achat.modePaiementLibelle || formatModePaiement(achat.modePaiement)}</td>
              <td>{formatMoney(achat.montantTotal)}</td>
              <td>{formatMoney(achat.montantPaye)}</td>
              <td>{formatMoney(achat.montantRestant)}</td>
              <td><span className={getStatusClass(achat.statut)}>{achat.statutLibelle || formatStatut(achat.statut)}</span></td>
              <td>{achat.agentPrenom} {achat.agentNom}</td>
              <td className="row-actions">
                <button type="button" className="secondary" onClick={() => openAchat(achat)}>{achat.statut === "BROUILLON" ? "Modifier" : "Voir"}</button>
                {achat.statut === "BROUILLON" && canCancel && <button type="button" className="danger" onClick={() => handleCancel(achat)}>Annuler</button>}
              </td>
            </tr>
          ))}
          {achats.length === 0 && <tr><td colSpan="10">Aucun achat trouvé</td></tr>}
        </tbody>
      </table>

      {selectedAchat && selectedAchat.statut !== "BROUILLON" && (
        <section className="history-section">
          <h3>Détail achat {selectedAchat.codeAchat}</h3>
          <table>
            <thead><tr><th>Article</th><th>Quantité</th><th>Prix</th><th>Remise</th><th>Montant</th></tr></thead>
            <tbody>{selectedAchat.lignes?.map((ligne) => (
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
