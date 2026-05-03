import { useEffect, useMemo, useRef, useState } from "react";
import { apiClient } from "./apiClient";

const EMPTY_FORM = {
  articleId: "",
  prixAchat: "",
  prixVente: "",
  dateDebut: ""
};

const EMPTY_CLOTURE_FORM = {
  dateFin: "",
  motifCloture: ""
};

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

export default function PrixPage({ auth }) {
  const [prix, setPrix] = useState([]);
  const [articles, setArticles] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [clotureForm, setClotureForm] = useState(EMPTY_CLOTURE_FORM);
  const [cloturing, setCloturing] = useState(null);
  const [articleSearch, setArticleSearch] = useState("");
  const [selectedArticle, setSelectedArticle] = useState(null);
  const [showArticleSuggestions, setShowArticleSuggestions] = useState(false);
  const [includeHistorique, setIncludeHistorique] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const articleSearchRef = useRef(null);

  const canRead = hasPermission(auth, "PRIX_READ");
  const canCreate = hasPermission(auth, "PRIX_CREATE");
  const canUpdate = hasPermission(auth, "PRIX_UPDATE");
  const normalizedArticleSearch = normalizeSearch(articleSearch);
  const articleSuggestions = useMemo(
    () => normalizedArticleSearch && showArticleSuggestions
      ? getUniqueArticleSuggestions(articles.filter((article) => articleMatchesSearch(article, normalizedArticleSearch)))
      : [],
    [articles, normalizedArticleSearch, showArticleSuggestions]
  );

  async function loadPrix() {
    if (!canRead) {
      return;
    }

    setLoading(true);
    setError("");

    try {
      const [prixResponse, articlesResponse] = await Promise.all([
        apiClient.getPrix(includeHistorique),
        apiClient.getPrixArticles()
      ]);
      setPrix(prixResponse);
      setArticles(articlesResponse);
    } catch {
      setError("Erreur lors du chargement des prix");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadPrix();
  }, [canRead, includeHistorique]);

  function updateField(name, value) {
    setForm((current) => ({ ...current, [name]: value }));
  }

  function updateClotureField(name, value) {
    setClotureForm((current) => ({ ...current, [name]: value }));
  }

  function updateArticleSearch(value) {
    setArticleSearch(value);
    setShowArticleSuggestions(Boolean(value.trim()));

    if (selectedArticle && value !== getArticleLabel(selectedArticle)) {
      setSelectedArticle(null);
      updateField("articleId", "");
    }
  }

  function selectArticle(article) {
    setSelectedArticle(article);
    setArticleSearch(getArticleLabel(article));
    setShowArticleSuggestions(false);
    updateField("articleId", String(article.id));
  }

  function changeSelectedArticle() {
    setSelectedArticle(null);
    setArticleSearch("");
    setShowArticleSuggestions(false);
    updateField("articleId", "");
    requestAnimationFrame(() => articleSearchRef.current?.focus());
  }

  function closeArticleSuggestions(event) {
    if (!event.currentTarget.contains(event.relatedTarget)) {
      setShowArticleSuggestions(false);
    }
  }

  function startCloture(prixArticle) {
    setCloturing(prixArticle);
    setClotureForm({ dateFin: prixArticle.dateDebut || "", motifCloture: "" });
    setError("");
    setSuccess("");
  }

  function cancelCloture() {
    setCloturing(null);
    setClotureForm(EMPTY_CLOTURE_FORM);
  }

  async function handleCreate(event) {
    event.preventDefault();

    if (!canCreate) {
      setError("Permission PRIX_CREATE requise");
      return;
    }

    const validationMessage = validateCreateForm(form);

    if (validationMessage) {
      setError(validationMessage);
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.createPrix({
        articleId: Number(form.articleId),
        prixAchat: Number(form.prixAchat),
        prixVente: Number(form.prixVente),
        dateDebut: form.dateDebut
      });
      setForm(EMPTY_FORM);
      setSelectedArticle(null);
      setArticleSearch("");
      setShowArticleSuggestions(false);
      setSuccess("Prix créé avec succès");
      await loadPrix();
    } catch (err) {
      console.error("Erreur lors de la création du prix", err);
      setError(getPrixCreateErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  async function handleCloture(event) {
    event.preventDefault();

    if (!cloturing || !canUpdate) {
      setError("Permission PRIX_UPDATE requise");
      return;
    }

    const validationMessage = validateClotureForm(clotureForm);

    if (validationMessage) {
      setError(validationMessage);
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.cloturerPrix(cloturing.id, {
        dateFin: clotureForm.dateFin,
        motifCloture: clotureForm.motifCloture.trim()
      });
      cancelCloture();
      setSuccess("Prix clôturé avec succès");
      await loadPrix();
    } catch (err) {
      console.error("Erreur lors de la clôture du prix", err);
      setError(err.message || "Erreur lors de la clôture du prix");
    } finally {
      setLoading(false);
    }
  }

  if (!canRead) {
    return <p>Permission PRIX_READ requise.</p>;
  }

  return (
    <section className="crud-page prix-page">
      {canCreate && (
        <form className="crud-form prix-form" onSubmit={handleCreate}>
          <h3>Nouveau prix</h3>

          <div className="span-2 article-autocomplete" onBlur={closeArticleSuggestions}>
            <label>
              Article
              <input
                ref={articleSearchRef}
                placeholder="Rechercher un article..."
                value={articleSearch}
                onChange={(event) => updateArticleSearch(event.target.value)}
                onFocus={() => setShowArticleSuggestions(Boolean(articleSearch.trim()))}
              />
            </label>

            {showArticleSuggestions && articleSearch.trim() && (
              <div className="suggestions article-suggestions">
                {articleSuggestions.length > 0 ? (
                  articleSuggestions.map((article) => (
                    <button key={article.id} type="button" onMouseDown={(event) => event.preventDefault()} onClick={() => selectArticle(article)}>
                      <strong>{getArticleLabel(article)}</strong>
                      <small>Marque : {article.marque || "-"} | Catégorie : {article.categorieLibelle || "-"}</small>
                    </button>
                  ))
                ) : (
                  <div className="suggestion-empty">Aucun article trouvé</div>
                )}
              </div>
            )}
          </div>

          <label>
            Prix d'achat
            <input type="number" min="0" step="0.01" value={form.prixAchat} onChange={(event) => updateField("prixAchat", event.target.value)} required />
          </label>

          <label>
            Prix de vente
            <input type="number" min="0" step="0.01" value={form.prixVente} onChange={(event) => updateField("prixVente", event.target.value)} required />
          </label>

          <label>
            Date début
            <input type="date" value={form.dateDebut} onChange={(event) => updateField("dateDebut", event.target.value)} required />
          </label>

          {selectedArticle && (
            <div className="selected-article-card">
              <div>
                <strong>Article sélectionné : {getArticleLabel(selectedArticle)}</strong>
                {(selectedArticle.marque || selectedArticle.categorieLibelle) && (
                  <small>Marque : {selectedArticle.marque || "-"} | Catégorie : {selectedArticle.categorieLibelle || "-"}</small>
                )}
              </div>
              <button type="button" className="secondary selected-article-change" onClick={changeSelectedArticle}>Changer</button>
            </div>
          )}

          <div className="form-actions">
            <button type="submit" disabled={loading}>Créer le prix</button>
          </div>
        </form>
      )}

      {cloturing && (
        <form className="crud-form prix-form" onSubmit={handleCloture}>
          <h3>Clôturer</h3>
          <label className="span-2">
            Prix
            <input value={cloturing.articleNomAffichage || cloturing.articleNom || ""} readOnly />
          </label>
          <label>
            Date fin
            <input type="date" value={clotureForm.dateFin} onChange={(event) => updateClotureField("dateFin", event.target.value)} required />
          </label>
          <label className="span-2">
            Motif de clôture
            <input value={clotureForm.motifCloture} onChange={(event) => updateClotureField("motifCloture", event.target.value)} required />
          </label>
          <div className="form-actions">
            <button type="button" className="secondary" onClick={cancelCloture}>Annuler</button>
            <button type="submit" disabled={loading}>Clôturer</button>
          </div>
        </form>
      )}

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}
      {loading && <p>Chargement...</p>}

      <label className="checkbox-row">
        <input type="checkbox" checked={includeHistorique} onChange={(event) => setIncludeHistorique(event.target.checked)} />
        Afficher l'historique
      </label>

      <table>
        <thead>
          <tr>
            <th>Article</th>
            <th>Marque</th>
            <th>Catégorie</th>
            <th>Prix d'achat</th>
            <th>Prix de vente</th>
            <th>Marge</th>
            <th>Taux de marge</th>
            <th>Date début</th>
            <th>Date fin</th>
            <th>Statut</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {prix.map((prixArticle) => (
            <tr key={prixArticle.id}>
              <td>
                <strong>{prixArticle.articleNomAffichage || prixArticle.articleNom}</strong>
                <small>{prixArticle.articleCode}</small>
              </td>
              <td>{prixArticle.articleMarque || "-"}</td>
              <td>{prixArticle.categorieLibelle || "-"}</td>
              <td>{formatMoney(prixArticle.prixAchat)}</td>
              <td>{formatMoney(prixArticle.prixVente)}</td>
              <td>{formatMoney(prixArticle.marge)}</td>
              <td>{formatPercent(prixArticle.tauxMarge)}</td>
              <td>{formatDate(prixArticle.dateDebut)}</td>
              <td>{formatDate(prixArticle.dateFin)}</td>
              <td>
                <span className={prixArticle.actif ? "status-badge status-normal" : "status-badge status-muted"}>
                  {prixArticle.statut || (prixArticle.actif ? "Courant" : "Clôturé")}
                </span>
              </td>
              <td className="row-actions">
                {canUpdate && prixArticle.actif && <button type="button" onClick={() => startCloture(prixArticle)}>Clôturer</button>}
              </td>
            </tr>
          ))}
          {prix.length === 0 && (
            <tr>
              <td colSpan="11">Aucun prix trouvé</td>
            </tr>
          )}
        </tbody>
      </table>
    </section>
  );
}

function validateCreateForm(form) {
  if (!form.articleId) return "Veuillez sélectionner un article";
  if (!isPositiveOrZero(form.prixAchat)) return "Prix d'achat doit être positif ou égal à 0";
  if (!isPositiveOrZero(form.prixVente)) return "Prix de vente doit être positif ou égal à 0";
  if (Number(form.prixVente) < Number(form.prixAchat)) return "Le prix de vente doit être supérieur ou égal au prix d'achat";
  if (!form.dateDebut) return "Date début obligatoire";
  return "";
}

function getPrixCreateErrorMessage(error) {
  const message = error?.message || "";
  const normalizedMessage = normalizeSearch(message);

  if (
    normalizedMessage.includes("un prix existe deja")
    || normalizedMessage.includes("un prix existe déjà")
    || normalizedMessage.includes("duplicate entry")
    || normalizedMessage.includes("article_id")
  ) {
    return "Un prix existe déjà pour cet article à cette date dans cette succursale.";
  }

  return message || "Erreur lors de la création du prix";
}

function validateClotureForm(form) {
  if (!form.dateFin) return "Date fin obligatoire";
  if (!form.motifCloture.trim()) return "Motif de clôture obligatoire";
  return "";
}

function isPositiveOrZero(value) {
  return value !== "" && !Number.isNaN(Number(value)) && Number(value) >= 0;
}

function articleMatchesSearch(article, search) {
  return [article.codeArticle, article.nom, article.nomAffichage, article.marque, article.categorieLibelle, article.codeBarre]
    .some((value) => normalizeSearch(value).includes(search));
}

function getUniqueArticleSuggestions(articles) {
  const seen = new Set();
  const suggestions = [];

  for (const article of articles) {
    const key = String(article.id || normalizeSearch(getArticleLabel(article)));
    if (seen.has(key)) continue;
    seen.add(key);
    suggestions.push(article);
    if (suggestions.length === 8) break;
  }

  return suggestions;
}

function getArticleLabel(article) {
  return `${article.codeArticle || "-"} — ${article.nomAffichage || article.nom || ""}`;
}

function normalizeSearch(value) {
  return (value || "").trim().toLowerCase();
}

function formatMoney(value) {
  if (value === null || value === undefined || value === "") return "-";
  return Number(value).toLocaleString("fr-FR", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function formatPercent(value) {
  if (value === null || value === undefined || value === "") return "-";
  return `${Number(value).toLocaleString("fr-FR", { minimumFractionDigits: 2, maximumFractionDigits: 2 })} %`;
}

function formatDate(value) {
  return value || "-";
}
