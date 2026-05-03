import { useEffect, useMemo, useState } from "react";
import { apiClient } from "./apiClient";

const EMPTY_FORM = {
  succursaleDestinationId: "",
  commentaire: ""
};

const EMPTY_LINE_FORM = {
  quantite: "",
  commentaire: ""
};

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

export default function TransfertPage({ auth }) {
  const [transferts, setTransferts] = useState([]);
  const [stocks, setStocks] = useState([]);
  const [succursales, setSuccursales] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [lineForm, setLineForm] = useState(EMPTY_LINE_FORM);
  const [lignes, setLignes] = useState([]);
  const [editing, setEditing] = useState(null);
  const [articleSearch, setArticleSearch] = useState("");
  const [showSuggestions, setShowSuggestions] = useState(false);
  const [selectedStock, setSelectedStock] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const canRead = hasPermission(auth, "TRANSFERT_READ");
  const canCreate = hasPermission(auth, "TRANSFERT_CREATE");
  const canValidate = hasPermission(auth, "TRANSFERT_VALIDATE");
  const canCancel = hasPermission(auth, "TRANSFERT_CANCEL");
  const normalizedArticleSearch = normalizeSearch(articleSearch);
  const destinationOptions = succursales.filter((succursale) => Number(succursale.id) !== Number(auth?.succursaleId));
  const articleSuggestions = useMemo(
    () => normalizedArticleSearch && showSuggestions
      ? getStockSuggestions(stocks.filter((stock) => stockMatchesSearch(stock, normalizedArticleSearch)))
      : [],
    [stocks, normalizedArticleSearch, showSuggestions]
  );

  async function loadData() {
    if (!canRead) {
      return;
    }

    setLoading(true);
    setError("");

    try {
      const [transfertsResponse, stocksResponse, succursalesResponse] = await Promise.all([
        apiClient.getTransferts(),
        apiClient.getTransfertStocksSource(),
        apiClient.getTransfertSuccursalesDestination()
      ]);
      setTransferts(transfertsResponse);
      setStocks(stocksResponse);
      setSuccursales(succursalesResponse);
    } catch (err) {
      console.error("Erreur lors du chargement des transferts", err);
      setError("Erreur lors du chargement des transferts");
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
    if (selectedStock && value !== getStockArticleLabel(selectedStock)) {
      setSelectedStock(null);
    }
  }

  function selectStock(stock) {
    setSelectedStock(stock);
    setArticleSearch(getStockArticleLabel(stock));
    setShowSuggestions(false);
  }

  function addLine() {
    setError("");
    setSuccess("");

    if (!selectedStock) {
      setError("Veuillez sélectionner un article");
      return;
    }
    if (!isValidPositive(lineForm.quantite)) {
      setError("La quantité doit être supérieure à 0");
      return;
    }
    if (Number(lineForm.quantite) > Number(selectedStock.quantite)) {
      setError("Quantité insuffisante dans la succursale source");
      return;
    }
    if (lignes.some((ligne) => Number(ligne.articleId) === Number(selectedStock.articleId))) {
      setError("Cet article est déjà ajouté au transfert");
      return;
    }

    setLignes((current) => [
      ...current,
      {
        articleId: selectedStock.articleId,
        articleCode: selectedStock.articleCode,
        articleNomAffichage: selectedStock.articleNomAffichage || selectedStock.articleNom,
        articleMarque: selectedStock.articleMarque,
        categorieLibelle: selectedStock.categorieLibelle,
        uniteStockLibelle: selectedStock.uniteStockLibelle,
        stockDisponible: selectedStock.quantite,
        quantite: lineForm.quantite,
        commentaire: normalizeOptionalText(lineForm.commentaire) || ""
      }
    ]);
    setSelectedStock(null);
    setArticleSearch("");
    setLineForm(EMPTY_LINE_FORM);
  }

  function removeLine(articleId) {
    setLignes((current) => current.filter((ligne) => Number(ligne.articleId) !== Number(articleId)));
  }

  function buildPayload() {
    return {
      succursaleDestinationId: Number(form.succursaleDestinationId),
      commentaire: normalizeOptionalText(form.commentaire),
      lignes: lignes.map((ligne) => ({
        articleId: Number(ligne.articleId),
        quantite: Number(ligne.quantite),
        commentaire: normalizeOptionalText(ligne.commentaire)
      }))
    };
  }

  function validateForm() {
    if (!form.succursaleDestinationId) {
      return "Veuillez sélectionner une succursale destination";
    }
    if (Number(form.succursaleDestinationId) === Number(auth?.succursaleId)) {
      return "La succursale source et la succursale destination doivent être différentes";
    }
    if (lignes.length === 0) {
      return "Veuillez ajouter au moins une ligne de transfert";
    }
    return "";
  }

  async function saveDraft() {
    const validationMessage = validateForm();
    if (validationMessage) {
      setSuccess("");
      setError(validationMessage);
      return null;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      const response = editing
        ? await apiClient.updateTransfert(editing.id, buildPayload())
        : await apiClient.createTransfert(buildPayload());
      setEditing(response);
      setSuccess("Transfert enregistré en brouillon");
      await loadData();
      return response;
    } catch (err) {
      setError(err.message || "Erreur lors de l'enregistrement du transfert");
      return null;
    } finally {
      setLoading(false);
    }
  }

  async function handleSaveDraft(event) {
    event.preventDefault();
    await saveDraft();
  }

  async function handleValidateTransfer() {
    const draft = editing || await saveDraft();
    if (!draft) {
      return;
    }
    if (!window.confirm("Voulez-vous valider ce transfert ? Cette action modifiera les quantités en stock.")) {
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.validateTransfert(draft.id);
      resetForm();
      setSuccess("Transfert validé avec succès");
      await loadData();
    } catch (err) {
      setError(err.message || "Erreur lors de la validation du transfert");
    } finally {
      setLoading(false);
    }
  }

  async function validateExistingTransfer(transfert) {
    if (!window.confirm("Voulez-vous valider ce transfert ? Cette action modifiera les quantités en stock.")) {
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.validateTransfert(transfert.id);
      if (editing?.id === transfert.id) {
        resetForm();
      }
      setSuccess("Transfert validé avec succès");
      await loadData();
    } catch (err) {
      setError(err.message || "Erreur lors de la validation du transfert");
    } finally {
      setLoading(false);
    }
  }

  async function handleCancelTransfer(transfert) {
    if (!window.confirm("Voulez-vous annuler ce transfert brouillon ?")) {
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.cancelTransfert(transfert.id);
      if (editing?.id === transfert.id) {
        resetForm();
      }
      setSuccess("Transfert annulé avec succès");
      await loadData();
    } catch (err) {
      setError(err.message || "Erreur lors de l'annulation du transfert");
    } finally {
      setLoading(false);
    }
  }

  async function editTransfer(transfert) {
    setLoading(true);
    setError("");
    setSuccess("");

    try {
      const detail = await apiClient.getTransfert(transfert.id);
      setEditing(detail);
      setForm({
        succursaleDestinationId: String(detail.succursaleDestinationId || ""),
        commentaire: detail.commentaire || ""
      });
      setLignes((detail.lignes || []).map((ligne) => ({
        articleId: ligne.articleId,
        articleCode: ligne.articleCode,
        articleNomAffichage: ligne.articleNomAffichage || ligne.articleNom,
        articleMarque: ligne.articleMarque,
        categorieLibelle: ligne.categorieLibelle,
        uniteStockLibelle: ligne.uniteStockLibelle,
        stockDisponible: findStockQuantity(ligne.articleId, stocks),
        quantite: toInputValue(ligne.quantite),
        commentaire: ligne.commentaire || ""
      })));
    } catch (err) {
      setError(err.message || "Erreur lors du chargement du transfert");
    } finally {
      setLoading(false);
    }
  }

  function resetForm() {
    setEditing(null);
    setForm(EMPTY_FORM);
    setLineForm(EMPTY_LINE_FORM);
    setLignes([]);
    setSelectedStock(null);
    setArticleSearch("");
    setShowSuggestions(false);
  }

  if (!canRead) {
    return <p>Permission TRANSFERT_READ requise.</p>;
  }

  return (
    <section className="crud-page transfert-page">
      {canCreate && (
        <form className="crud-form transfert-form" onSubmit={handleSaveDraft}>
          <h3>{editing ? `Transfert ${editing.codeTransfert}` : "Nouveau transfert"}</h3>

          <div className="session-agent">
            <strong>Succursale source</strong>
            <span>{auth?.succursaleCode} - {auth?.succursaleNom}</span>
          </div>

          <label>
            Succursale destination
            <select value={form.succursaleDestinationId} onChange={(event) => updateForm("succursaleDestinationId", event.target.value)} required>
              <option value="">Sélectionner une succursale</option>
              {destinationOptions.map((succursale) => (
                <option key={succursale.id} value={succursale.id}>
                  {succursale.codeSuccursale} - {succursale.nom}
                </option>
              ))}
            </select>
          </label>

          <label className="span-2">
            Commentaire
            <input value={form.commentaire} onChange={(event) => updateForm("commentaire", event.target.value)} />
          </label>

          <div className="span-2 article-autocomplete" onBlur={(event) => !event.currentTarget.contains(event.relatedTarget) && setShowSuggestions(false)}>
            <label>
              Recherche article
              <input
                placeholder="Rechercher un article à transférer..."
                value={articleSearch}
                onChange={(event) => updateArticleSearch(event.target.value)}
                onFocus={() => setShowSuggestions(Boolean(articleSearch.trim()))}
              />
            </label>
            {showSuggestions && articleSearch.trim() && (
              <div className="suggestions article-suggestions">
                {articleSuggestions.length > 0 ? (
                  articleSuggestions.map((stock) => (
                    <button key={stock.id} type="button" onMouseDown={(event) => event.preventDefault()} onClick={() => selectStock(stock)}>
                      <strong>{getStockArticleLabel(stock)}</strong>
                      <small>
                        Marque : {stock.articleMarque || "-"} | Catégorie : {stock.categorieLibelle || "-"} | Disponible : {formatNumber(stock.quantite)}
                      </small>
                    </button>
                  ))
                ) : (
                  <div className="suggestion-empty">Aucun article trouvé</div>
                )}
              </div>
            )}
          </div>

          <label>
            Quantité
            <input type="number" min="0.001" step="any" value={lineForm.quantite} onChange={(event) => setLineForm((current) => ({ ...current, quantite: event.target.value }))} />
          </label>

          <label>
            Commentaire ligne
            <input value={lineForm.commentaire} onChange={(event) => setLineForm((current) => ({ ...current, commentaire: event.target.value }))} />
          </label>

          <div className="form-actions">
            <button type="button" className="secondary" onClick={addLine}>Ajouter ligne</button>
          </div>

          {lignes.length > 0 && (
            <section className="selected-correction-lines transfert-lines">
              <h3>Articles ajoutés</h3>
              <table>
                <thead>
                  <tr>
                    <th>Article</th>
                    <th>Marque</th>
                    <th>Catégorie</th>
                    <th>Disponible source</th>
                    <th>Quantité</th>
                    <th>Commentaire</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {lignes.map((ligne) => (
                    <tr key={ligne.articleId}>
                      <td><strong>{ligne.articleNomAffichage}</strong><small>{ligne.articleCode}</small></td>
                      <td>{ligne.articleMarque || "-"}</td>
                      <td>{ligne.categorieLibelle || "-"}</td>
                      <td>{formatNumber(ligne.stockDisponible)}</td>
                      <td>{formatNumber(ligne.quantite)}</td>
                      <td>{ligne.commentaire || "-"}</td>
                      <td><button type="button" className="secondary" onClick={() => removeLine(ligne.articleId)}>Retirer</button></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </section>
          )}

          <div className="form-actions transfert-actions">
            {editing && <button type="button" className="secondary" onClick={resetForm}>Nouveau transfert</button>}
            <button type="submit" disabled={loading}>Enregistrer brouillon</button>
            {canValidate && <button type="button" onClick={handleValidateTransfer} disabled={loading}>Valider transfert</button>}
          </div>
        </form>
      )}

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}
      {loading && <p>Chargement...</p>}

      <table>
        <thead>
          <tr>
            <th>Code</th>
            <th>Date</th>
            <th>Source</th>
            <th>Destination</th>
            <th>Nombre de lignes</th>
            <th>Statut</th>
            <th>Créé par</th>
            <th>Validé par</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {transferts.map((transfert) => (
            <tr key={transfert.id}>
              <td>{transfert.codeTransfert || "-"}</td>
              <td>{formatDate(transfert.dateTransfert)}</td>
              <td>{transfert.succursaleSourceNom || "-"}</td>
              <td>{transfert.succursaleDestinationNom || "-"}</td>
              <td>{transfert.nombreLignes ?? 0}</td>
              <td><span className={getStatusClass(transfert.statut)}>{formatStatut(transfert.statut)}</span></td>
              <td>{transfert.creeParNom || "-"}</td>
              <td>{transfert.validatedByNom || "-"}</td>
              <td className="row-actions">
                <button type="button" className="secondary" onClick={() => editTransfer(transfert)}>
                  {transfert.statut === "BROUILLON" ? "Modifier" : "Voir"}
                </button>
                {transfert.statut === "BROUILLON" && canValidate && <button type="button" onClick={() => validateExistingTransfer(transfert)}>Valider</button>}
                {transfert.statut === "BROUILLON" && canCancel && <button type="button" className="danger" onClick={() => handleCancelTransfer(transfert)}>Annuler</button>}
              </td>
            </tr>
          ))}
          {transferts.length === 0 && (
            <tr>
              <td colSpan="9">Aucun transfert trouvé</td>
            </tr>
          )}
        </tbody>
      </table>
    </section>
  );
}

function stockMatchesSearch(stock, search) {
  return [
    stock.articleCode,
    stock.articleNom,
    stock.articleNomAffichage,
    stock.articleMarque,
    stock.categorieLibelle,
    stock.articleCodeBarre
  ].some((value) => normalizeSearch(value).includes(search));
}

function getStockSuggestions(stocks) {
  const suggestions = [];
  const seen = new Set();
  for (const stock of stocks) {
    const key = String(stock.articleId);
    if (seen.has(key)) {
      continue;
    }
    seen.add(key);
    suggestions.push(stock);
    if (suggestions.length === 8) {
      break;
    }
  }
  return suggestions;
}

function findStockQuantity(articleId, stocks) {
  const stock = stocks.find((item) => Number(item.articleId) === Number(articleId));
  return stock?.quantite ?? "-";
}

function getStockArticleLabel(stock) {
  return `${stock.articleCode || "-"} - ${stock.articleNomAffichage || stock.articleNom || ""}`;
}

function isValidPositive(value) {
  return value !== "" && !Number.isNaN(Number(value)) && Number(value) > 0;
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
  if (value === null || value === undefined || value === "") {
    return "-";
  }
  return Number(value).toLocaleString("fr-FR");
}

function formatDate(value) {
  if (!value) {
    return "-";
  }
  return new Date(value).toLocaleString("fr-FR");
}

function formatStatut(statut) {
  if (statut === "BROUILLON") return "Brouillon";
  if (statut === "VALIDE") return "Validé";
  if (statut === "ANNULE") return "Annulé";
  return statut || "-";
}

function getStatusClass(statut) {
  if (statut === "BROUILLON") return "status-badge status-muted";
  if (statut === "VALIDE") return "status-badge status-normal";
  if (statut === "ANNULE") return "status-badge status-warning";
  return "status-badge status-muted";
}
