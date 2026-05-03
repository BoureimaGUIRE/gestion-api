import { useEffect, useMemo, useRef, useState } from "react";
import { apiClient } from "./apiClient";

const EMPTY_INIT_FORM = {
  articleId: "",
  quantite: "",
  seuilAlerte: "",
  commentaire: ""
};

const EMPTY_EDIT_FORM = {
  quantite: "",
  seuilAlerte: "",
  commentaire: ""
};

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

export default function StockPage({ auth }) {
  const [stocks, setStocks] = useState([]);
  const [availableArticles, setAvailableArticles] = useState([]);
  const [mouvements, setMouvements] = useState([]);
  const [initForm, setInitForm] = useState(EMPTY_INIT_FORM);
  const [editForm, setEditForm] = useState(EMPTY_EDIT_FORM);
  const [editing, setEditing] = useState(null);
  const [search, setSearch] = useState("");
  const [articleSearch, setArticleSearch] = useState("");
  const [selectedArticle, setSelectedArticle] = useState(null);
  const [showArticleSuggestions, setShowArticleSuggestions] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const articleSearchRef = useRef(null);

  const canRead = hasPermission(auth, "STOCK_READ");
  const canUpdate = hasPermission(auth, "STOCK_UPDATE");
  const normalizedSearch = normalizeSearch(search);
  const normalizedArticleSearch = normalizeSearch(articleSearch);
  const filteredStocks = useMemo(
    () => normalizedSearch ? stocks.filter((stock) => stockMatchesSearch(stock, normalizedSearch)) : stocks,
    [stocks, normalizedSearch]
  );
  const articleSuggestions = useMemo(
    () => normalizedArticleSearch && showArticleSuggestions
      ? getUniqueArticleSuggestions(availableArticles.filter((article) => articleMatchesSearch(article, normalizedArticleSearch)))
      : [],
    [availableArticles, normalizedArticleSearch, showArticleSuggestions]
  );

  async function loadStock() {
    if (!canRead) {
      return;
    }

    setLoading(true);
    setError("");

    try {
      const [stockResponse, articlesResponse, mouvementsResponse] = await Promise.all([
        apiClient.getStocks(),
        apiClient.getStockAvailableArticles(),
        apiClient.getStockMouvements()
      ]);

      setStocks(stockResponse);
      setAvailableArticles(articlesResponse);
      setMouvements(mouvementsResponse);
    } catch {
      setError("Erreur lors du chargement du stock");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadStock();
  }, [canRead]);

  function updateInitField(name, value) {
    setInitForm((current) => ({ ...current, [name]: value }));
  }

  function updateArticleSearch(value) {
    setArticleSearch(value);
    setShowArticleSuggestions(Boolean(value.trim()));

    if (selectedArticle && value !== getArticleLabel(selectedArticle)) {
      setSelectedArticle(null);
      updateInitField("articleId", "");
    }
  }

  function selectArticle(article) {
    setSelectedArticle(article);
    setArticleSearch(getArticleLabel(article));
    setShowArticleSuggestions(false);
    updateInitField("articleId", String(article.id));
  }

  function changeSelectedArticle() {
    setSelectedArticle(null);
    setArticleSearch("");
    setShowArticleSuggestions(false);
    updateInitField("articleId", "");
    requestAnimationFrame(() => articleSearchRef.current?.focus());
  }

  function closeArticleSuggestions(event) {
    if (!event.currentTarget.contains(event.relatedTarget)) {
      setShowArticleSuggestions(false);
    }
  }

  function updateEditField(name, value) {
    setEditForm((current) => ({ ...current, [name]: value }));
  }

  function startEdit(stock) {
    setEditing(stock);
    setEditForm({
      quantite: toInputValue(stock.quantite),
      seuilAlerte: toInputValue(stock.seuilAlerte),
      commentaire: ""
    });
    setError("");
    setSuccess("");
  }

  function resetEdit() {
    setEditing(null);
    setEditForm(EMPTY_EDIT_FORM);
  }

  async function handleInitSubmit(event) {
    event.preventDefault();

    if (!canUpdate) {
      setError("Permission STOCK_UPDATE requise");
      return;
    }

    const validationMessage = validateInitForm(initForm);

    if (validationMessage) {
      setError(validationMessage);
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.initStock({
        articleId: Number(initForm.articleId),
        quantite: Number(initForm.quantite),
        seuilAlerte: Number(initForm.seuilAlerte),
        commentaire: normalizeOptionalText(initForm.commentaire)
      });
      setInitForm(EMPTY_INIT_FORM);
      setSelectedArticle(null);
      setArticleSearch("");
      setShowArticleSuggestions(false);
      setSuccess("Stock initialisé avec succès");
      await loadStock();
    } catch (err) {
      console.error("Erreur lors de l'initialisation du stock", err);
      setError("Erreur lors de l'initialisation du stock");
    } finally {
      setLoading(false);
    }
  }

  async function handleEditSubmit(event) {
    event.preventDefault();

    if (!editing || !canUpdate) {
      setError("Permission STOCK_UPDATE requise");
      return;
    }

    const validationMessage = validateEditForm(editForm, editing);

    if (validationMessage) {
      setError(validationMessage);
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.updateStock(editing.id, {
        quantite: editForm.quantite === "" ? null : Number(editForm.quantite),
        seuilAlerte: editForm.seuilAlerte === "" ? null : Number(editForm.seuilAlerte),
        commentaire: normalizeOptionalText(editForm.commentaire)
      });
      resetEdit();
      setSuccess("Stock mis à jour avec succès");
      await loadStock();
    } catch (err) {
      console.error("Erreur lors de la mise à jour du stock", err);
      setError("Erreur lors de la mise à jour du stock");
    } finally {
      setLoading(false);
    }
  }

  if (!canRead) {
    return <p>Permission STOCK_READ requise.</p>;
  }

  return (
    <section className="crud-page stock-page">
      {canUpdate && (
        <form className="crud-form stock-form" onSubmit={editing ? handleEditSubmit : handleInitSubmit}>
          <h3>{editing ? "Modifier le stock" : "Initialiser le stock"}</h3>

          {!editing && (
            <div className="span-2 article-autocomplete" onBlur={closeArticleSuggestions}>
              <label>
                Article
                <input
                  ref={articleSearchRef}
                  placeholder="Rechercher un article à initialiser…"
                  value={articleSearch}
                  onChange={(event) => updateArticleSearch(event.target.value)}
                  onFocus={() => setShowArticleSuggestions(Boolean(articleSearch.trim()))}
                  disabled={availableArticles.length === 0}
                />
              </label>

              {availableArticles.length === 0 && (
                <p className="field-help">Aucun article disponible pour initialisation</p>
              )}

              {showArticleSuggestions && articleSearch.trim() && (
                <div className="suggestions article-suggestions">
                  {articleSuggestions.length > 0 ? (
                    articleSuggestions.map((article) => (
                      <button
                        key={article.id}
                        type="button"
                        onMouseDown={(event) => event.preventDefault()}
                        onClick={() => selectArticle(article)}
                      >
                        <strong>{getArticleLabel(article)}</strong>
                        <small>
                          Marque : {article.marque || "-"} | Catégorie : {article.categorieLibelle || "-"} | Unité : {article.uniteStockLibelle || "-"}
                        </small>
                      </button>
                    ))
                  ) : (
                    <div className="suggestion-empty">Aucun article trouvé</div>
                  )}
                </div>
              )}
            </div>
          )}

          {editing && (
            <label className="span-2">
              Article
              <input value={editing.articleNomAffichage || editing.articleNom || ""} readOnly />
            </label>
          )}

          <label>
            Quantité
            <input
              type="number"
              min="0"
              step="any"
              value={editing ? editForm.quantite : initForm.quantite}
              onChange={(event) => editing ? updateEditField("quantite", event.target.value) : updateInitField("quantite", event.target.value)}
              required={!editing}
            />
          </label>

          <label>
            Seuil d'alerte
            <input
              type="number"
              min="0"
              step="any"
              value={editing ? editForm.seuilAlerte : initForm.seuilAlerte}
              onChange={(event) => editing ? updateEditField("seuilAlerte", event.target.value) : updateInitField("seuilAlerte", event.target.value)}
              required={!editing}
            />
          </label>

          <label className="span-2">
            Commentaire
            <input
              value={editing ? editForm.commentaire : initForm.commentaire}
              onChange={(event) => editing ? updateEditField("commentaire", event.target.value) : updateInitField("commentaire", event.target.value)}
              placeholder={editing ? "Obligatoire si la quantité change" : "Commentaire facultatif"}
            />
          </label>

          {!editing && selectedArticle && (
            <div className="selected-article-card">
              <div>
                <strong>Article sélectionné : {getArticleLabel(selectedArticle)}</strong>
                {(selectedArticle.marque || selectedArticle.categorieLibelle) && (
                  <small>
                    Marque : {selectedArticle.marque || "-"} | Catégorie : {selectedArticle.categorieLibelle || "-"}
                  </small>
                )}
              </div>
              <button type="button" className="secondary selected-article-change" onClick={changeSelectedArticle}>
                Changer
              </button>
            </div>
          )}

          <div className="form-actions">
            {editing && <button type="button" className="secondary" onClick={resetEdit}>Annuler</button>}
            <button type="submit" disabled={loading}>{editing ? "Modifier le stock" : "Initialiser le stock"}</button>
          </div>
        </form>
      )}

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}
      {loading && <p>Chargement...</p>}

      <div className="search-panel">
        <label>
          Recherche
          <input
            placeholder="Rechercher par article, marque, catégorie, code ou code-barres..."
            value={search}
            onChange={(event) => setSearch(event.target.value)}
          />
        </label>
        <button type="button" className="secondary reset-search-button" onClick={() => setSearch("")} disabled={!search}>
          Réinitialiser
        </button>
      </div>

      <table>
        <thead>
          <tr>
            <th>Article</th>
            <th>Marque</th>
            <th>Catégorie</th>
            <th>Unité de stock</th>
            <th>Quantité</th>
            <th>Seuil d'alerte</th>
            <th>Statut</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {filteredStocks.map((stock) => (
            <tr key={stock.id}>
              <td>
                <strong>{stock.articleNomAffichage || stock.articleNom}</strong>
                <small>{stock.articleCode}</small>
              </td>
              <td>{stock.articleMarque || "-"}</td>
              <td>{stock.categorieLibelle || "-"}</td>
              <td>{stock.uniteStockLibelle || "-"}</td>
              <td>{formatNumber(stock.quantite)}</td>
              <td>{formatNumber(stock.seuilAlerte)}</td>
              <td>
                <span className={stock.alerteStock ? "status-badge status-warning" : "status-badge status-normal"}>
                  {stock.alerteStock ? "Stock faible" : "Normal"}
                </span>
              </td>
              <td className="row-actions">
                {canUpdate && <button type="button" onClick={() => startEdit(stock)}>Modifier</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <section className="history-section">
        <h3>Derniers mouvements de stock</h3>
        <table>
          <thead>
            <tr>
              <th>Date</th>
              <th>Article</th>
              <th>Type mouvement</th>
              <th>Quantité</th>
              <th>Agent</th>
              <th>Référence</th>
              <th>Commentaire</th>
            </tr>
          </thead>
          <tbody>
            {mouvements.map((mouvement) => (
              <tr key={mouvement.id}>
                <td>{formatDate(mouvement.dateMouvement)}</td>
                <td>{mouvement.article || "-"}</td>
                <td>{formatTypeMouvement(mouvement.typeMouvement)}</td>
                <td>{formatNumber(mouvement.quantite)}</td>
                <td>{mouvement.agent || "-"}</td>
                <td>{mouvement.reference || "-"}</td>
                <td>{mouvement.commentaire || "-"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </section>
  );
}

function validateInitForm(form) {
  if (!form.articleId) {
    return "Veuillez sélectionner un article";
  }

  if (!isValidPositiveOrZero(form.quantite)) {
    return "Quantité doit être positive ou égale à 0";
  }

  if (!isValidPositiveOrZero(form.seuilAlerte)) {
    return "Seuil d'alerte doit être positif ou égal à 0";
  }

  return "";
}

function validateEditForm(form, editing) {
  if (form.quantite !== "" && !isValidPositiveOrZero(form.quantite)) {
    return "Quantité doit être positive ou égale à 0";
  }

  if (form.seuilAlerte !== "" && !isValidPositiveOrZero(form.seuilAlerte)) {
    return "Seuil d'alerte doit être positif ou égal à 0";
  }

  const quantiteChanged = form.quantite !== "" && Number(form.quantite) !== Number(editing.quantite);

  if (quantiteChanged && !form.commentaire.trim()) {
    return "Commentaire obligatoire si la quantité est modifiée";
  }

  return "";
}

function isValidPositiveOrZero(value) {
  return value !== "" && !Number.isNaN(Number(value)) && Number(value) >= 0;
}

function stockMatchesSearch(stock, search) {
  return [
    stock.articleNom,
    stock.articleNomAffichage,
    stock.articleMarque,
    stock.categorieLibelle,
    stock.articleCode,
    stock.articleCodeBarre
  ].some((value) => normalizeSearch(value).includes(search));
}

function articleMatchesSearch(article, search) {
  return [
    article.codeArticle,
    article.nom,
    article.nomAffichage,
    article.marque,
    article.categorieLibelle,
    article.codeBarre
  ].some((value) => normalizeSearch(value).includes(search));
}

function getUniqueArticleSuggestions(articles) {
  const seen = new Set();
  const suggestions = [];

  for (const article of articles) {
    const key = String(article.id || normalizeSearch(getArticleLabel(article)));

    if (seen.has(key)) {
      continue;
    }

    seen.add(key);
    suggestions.push(article);

    if (suggestions.length === 8) {
      break;
    }
  }

  return suggestions;
}

function getArticleLabel(article) {
  return `${article.codeArticle || "-"} — ${article.nomAffichage || article.nom || ""}`;
}

function normalizeSearch(value) {
  return (value || "").trim().toLowerCase();
}

function normalizeOptionalText(value) {
  if (value === null || value === undefined || value.trim() === "") {
    return null;
  }

  return value.trim();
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

function formatTypeMouvement(value) {
  if (value === "ENTREE") {
    return "Entrée";
  }

  if (value === "SORTIE") {
    return "Sortie";
  }

  if (value === "AJUSTEMENT") {
    return "Ajustement";
  }

  return value || "-";
}

function formatDate(value) {
  if (!value) {
    return "-";
  }

  return new Date(value).toLocaleString("fr-FR");
}
