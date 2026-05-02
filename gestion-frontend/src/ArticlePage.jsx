import { useEffect, useMemo, useRef, useState } from "react";
import { apiClient } from "./apiClient";
import { getStatusLabel, isAdmin } from "./crudStatus";

const EMPTY_FORM = {
  codeArticle: "",
  codeBarre: "",
  nom: "",
  marque: "",
  categorieId: "",
  uniteStockId: "",
  uniteDetailId: "",
  quantiteParUnite: "",
  poids: "",
  unitePoids: "",
  longueur: "",
  largeur: "",
  hauteur: "",
  epaisseur: "",
  uniteDimension: ""
};

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

function toPayload(form, editing) {
  const payload = {
    codeBarre: normalizeOptionalText(form.codeBarre),
    nom: form.nom,
    marque: form.marque || null,
    categorieId: form.categorieId ? Number(form.categorieId) : null,
    uniteStockId: form.uniteStockId ? Number(form.uniteStockId) : null,
    uniteDetailId: form.uniteDetailId ? Number(form.uniteDetailId) : null,
    quantiteParUnite: toNumberOrNull(form.quantiteParUnite),
    poids: toNumberOrNull(form.poids),
    unitePoids: form.unitePoids || null,
    longueur: toNumberOrNull(form.longueur),
    largeur: toNumberOrNull(form.largeur),
    hauteur: toNumberOrNull(form.hauteur),
    epaisseur: toNumberOrNull(form.epaisseur),
    uniteDimension: form.uniteDimension || null
  };

  if (editing) {
    payload.codeArticle = form.codeArticle;
  }

  return payload;
}

export default function ArticlePage({ auth }) {
  const [articles, setArticles] = useState([]);
  const [categories, setCategories] = useState([]);
  const [unitesMesure, setUnitesMesure] = useState([]);
  const [unitesPoids, setUnitesPoids] = useState([]);
  const [unitesDimension, setUnitesDimension] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editing, setEditing] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [showInactive, setShowInactive] = useState(false);
  const [search, setSearch] = useState("");
  const [showSuggestions, setShowSuggestions] = useState(false);
  const categorieSelectRef = useRef(null);

  const admin = isAdmin(auth);
  const canRead = hasPermission(auth, "ARTICLE_READ");
  const canCreate = hasPermission(auth, "ARTICLE_CREATE");
  const canUpdate = hasPermission(auth, "ARTICLE_UPDATE");
  const canDelete = hasPermission(auth, "ARTICLE_DELETE");
  const canSubmit = editing ? canUpdate : canCreate;
  const categoriesById = new Map(categories.map((categorie) => [categorie.id, categorie]));
  const unitesById = new Map(unitesMesure.map((unite) => [unite.id, unite]));
  const normalizedSearch = normalizeSearch(search);
  const filteredArticles = useMemo(
    () => normalizedSearch
      ? articles.filter((article) => articleMatchesSearch(article, normalizedSearch, getCategorieLibelle(article)))
      : articles,
    [articles, normalizedSearch, categories]
  );
  const articleSuggestions = useMemo(
    () => normalizedSearch && showSuggestions
      ? getUniqueArticleSuggestions(filteredArticles)
      : [],
    [filteredArticles, normalizedSearch, showSuggestions]
  );

  async function loadArticles() {
    if (!canRead) {
      return;
    }

    setLoading(true);
    setError("");

    try {
      setArticles(await apiClient.getArticles(admin && showInactive));
    } catch {
      setError("Erreur lors du chargement des articles");
    } finally {
      setLoading(false);
    }
  }

  async function loadCategories() {
    try {
      setCategories(await apiClient.getCategories());
    } catch {
      setError("Erreur lors du chargement des catégories");
    }
  }

  async function loadUnitesMesure() {
    try {
      const [allResponse, poidsResponse, dimensionResponse] = await Promise.all([
        apiClient.getUnitesMesure(),
        apiClient.getUnitesMesure("POIDS"),
        apiClient.getUnitesMesure("DIMENSION")
      ]);

      setUnitesMesure(allResponse);
      setUnitesPoids(poidsResponse);
      setUnitesDimension(dimensionResponse);
    } catch {
      setError("Erreur lors du chargement des unités de mesure");
    }
  }

  useEffect(() => {
    loadArticles();
    loadCategories();
    loadUnitesMesure();
  }, [canRead, showInactive, admin]);

  function updateField(name, value) {
    setForm((current) => ({ ...current, [name]: value }));
  }

  function startEdit(article) {
    setEditing(article);
    setSuccess("");
    setError("");
    setForm({
      codeArticle: article.codeArticle || "",
      codeBarre: article.codeBarre || "",
      nom: article.nom || "",
      marque: article.marque || "",
      categorieId: article.categorieId ? String(article.categorieId) : "",
      uniteStockId: article.uniteStockId ? String(article.uniteStockId) : "",
      uniteDetailId: article.uniteDetailId ? String(article.uniteDetailId) : "",
      quantiteParUnite: toInputValue(article.quantiteParUnite),
      poids: toInputValue(article.poids),
      unitePoids: article.unitePoids || "",
      longueur: toInputValue(article.longueur),
      largeur: toInputValue(article.largeur),
      hauteur: toInputValue(article.hauteur),
      epaisseur: toInputValue(article.epaisseur),
      uniteDimension: article.uniteDimension || ""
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

    const validationMessage = validateArticleForm(form);

    if (validationMessage) {
      setError(validationMessage);
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      if (editing) {
        await apiClient.updateArticle(editing.id, toPayload(form, true));
        setSuccess("Article modifié avec succès");
      } else {
        await apiClient.createArticle(toPayload(form, false));
        setSuccess("Article créé avec succès");
        resetForm();
      }

      await loadArticles();
    } catch (err) {
      setError(getArticleSaveErrorMessage(err, editing));
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(article) {
    if (!canDelete || !window.confirm(`Supprimer ${article.nom} ?`)) {
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.deleteArticle(article.id);
      setSuccess("Article supprimé avec succès");
      await loadArticles();
    } catch {
      setError("Erreur lors de la suppression de l’article");
    } finally {
      setLoading(false);
    }
  }

  function getCategorieLibelle(article) {
    if (article.categorieLibelle) {
      return article.categorieLibelle;
    }

    return categoriesById.get(article.categorieId)?.libelle || "-";
  }

  function getUniteLibelle(uniteId, fallback) {
    if (fallback) {
      return fallback;
    }

    return unitesById.get(uniteId)?.libelle || "-";
  }

  function formatMeasure(value, unite) {
    if (value === null || value === undefined || value === "") {
      return "-";
    }

    return unite ? `${value} ${unite}` : String(value);
  }

  function formatDimensions(article) {
    const dimensions = [
      article.longueur,
      article.largeur,
      article.hauteur,
      article.epaisseur
    ].filter((value) => value !== null && value !== undefined && value !== "");

    if (dimensions.length === 0) {
      return "-";
    }

    const value = dimensions.join(" x ");
    return article.uniteDimension ? `${value} ${article.uniteDimension}` : value;
  }

  function getConditionnementHelp() {
    if (!form.uniteStockId || !form.quantiteParUnite || !form.uniteDetailId) {
      return "Renseignez le conditionnement de l’article.";
    }

    const uniteStock = unitesById.get(Number(form.uniteStockId));
    const uniteDetail = unitesById.get(Number(form.uniteDetailId));

    if (!uniteStock || !uniteDetail) {
      return "Renseignez le conditionnement de l’article.";
    }

    return `1 ${uniteStock.libelle} = ${form.quantiteParUnite} ${formatConditionnementUniteDetail(uniteDetail)}`;
  }

  function selectSuggestion(article) {
    setSearch(article.nomAffichage || article.nom || "");
    setShowSuggestions(false);
  }

  function resetSearch() {
    setSearch("");
    setShowSuggestions(false);
  }

  function updateSearch(value) {
    setSearch(value);
    setShowSuggestions(Boolean(value.trim()));
  }

  function closeSuggestions(event) {
    if (!event.currentTarget.contains(event.relatedTarget)) {
      setShowSuggestions(false);
    }
  }

  function handleCodeBarreKeyDown(event) {
    if (event.key !== "Enter") {
      return;
    }

    event.preventDefault();
    categorieSelectRef.current?.focus();
  }

  if (!canRead) {
    return <p>Permission ARTICLE_READ requise.</p>;
  }

  return (
    <section className="crud-page">
      <form className="crud-form article-form" onSubmit={handleSubmit}>
        <h3>{editing ? "Modifier un article" : "Créer un article"}</h3>

        {editing && (
          <label>
            Code article
            <input value={form.codeArticle} readOnly />
          </label>
        )}
        <fieldset className="form-section article-section">
          <legend>Informations générales</legend>
          <label className="span-2">
            Nom
            <input placeholder="Nom" value={form.nom} onChange={(event) => updateField("nom", event.target.value)} required />
          </label>
          <label>
            Marque
            <input placeholder="Marque facultative" value={form.marque} onChange={(event) => updateField("marque", event.target.value)} />
          </label>
          <label>
            Code-barres
            <input
              placeholder="Scanner ou saisir le code-barres"
              value={form.codeBarre}
              onChange={(event) => updateField("codeBarre", event.target.value)}
              onKeyDown={handleCodeBarreKeyDown}
            />
            <span className="field-help">Scannez le code-barres ou saisissez-le manuellement.</span>
          </label>
          <label>
            Catégorie
            <select ref={categorieSelectRef} value={form.categorieId} onChange={(event) => updateField("categorieId", event.target.value)}>
              <option value="">Aucune catégorie</option>
              {categories.map((categorie) => (
                <option key={categorie.id} value={categorie.id}>
                  {categorie.libelle}
                </option>
              ))}
            </select>
          </label>
        </fieldset>

        <fieldset className="form-section article-section conditionnement-section">
          <legend>Conditionnement / unité de vente</legend>
          <label>
            Unité de stock
            <select value={form.uniteStockId} onChange={(event) => updateField("uniteStockId", event.target.value)} required>
              <option value="">Aucune unité</option>
              {unitesMesure.map((unite) => (
                <option key={unite.id} value={unite.id}>
                  {unite.libelle}
                </option>
              ))}
            </select>
          </label>
          <label>
            Quantité par unité
            <input type="number" min="0.000001" step="any" placeholder="Quantité par unité" value={form.quantiteParUnite} onChange={(event) => updateField("quantiteParUnite", event.target.value)} />
          </label>
          <label>
            Unité de détail
            <select value={form.uniteDetailId} onChange={(event) => updateField("uniteDetailId", event.target.value)}>
              <option value="">Aucune unité</option>
              {unitesMesure.map((unite) => (
                <option key={unite.id} value={unite.id}>
                  {unite.libelle}
                </option>
              ))}
            </select>
          </label>
          <p className="conditionnement-help">{getConditionnementHelp()}</p>
        </fieldset>

        <fieldset className="form-section article-section dimensions-section">
          <legend>Dimensions et caractéristiques</legend>
          <label>
            Poids
            <input type="number" min="0.000001" step="any" placeholder="Poids" value={form.poids} onChange={(event) => updateField("poids", event.target.value)} />
          </label>
          <label className="unit-field unit-field-short">
            Unité du poids
            <select value={form.unitePoids} onChange={(event) => updateField("unitePoids", event.target.value)}>
              <option value="">Aucune unité</option>
              {unitesPoids.map((unite) => (
                <option key={unite.id} value={unite.code}>
                  {unite.libelle}
                </option>
              ))}
            </select>
          </label>
          <label>
            Longueur
            <input type="number" min="0.000001" step="any" placeholder="Longueur" value={form.longueur} onChange={(event) => updateField("longueur", event.target.value)} />
          </label>
          <label>
            Largeur
            <input type="number" min="0.000001" step="any" placeholder="Largeur" value={form.largeur} onChange={(event) => updateField("largeur", event.target.value)} />
          </label>
          <label>
            Hauteur
            <input type="number" min="0.000001" step="any" placeholder="Hauteur" value={form.hauteur} onChange={(event) => updateField("hauteur", event.target.value)} />
          </label>
          <label>
            Épaisseur
            <input type="number" min="0.000001" step="any" placeholder="Épaisseur" value={form.epaisseur} onChange={(event) => updateField("epaisseur", event.target.value)} />
          </label>
          <label className="unit-field">
            Unité de dimension
            <select value={form.uniteDimension} onChange={(event) => updateField("uniteDimension", event.target.value)}>
              <option value="">Aucune unité</option>
              {unitesDimension.map((unite) => (
                <option key={unite.id} value={unite.code}>
                  {unite.libelle}
                </option>
              ))}
            </select>
          </label>
        </fieldset>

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

      <div className="search-panel" onBlur={closeSuggestions}>
        <label>
          Recherche
          <input
            placeholder="Rechercher un article…"
            value={search}
            onChange={(event) => updateSearch(event.target.value)}
            onFocus={() => setShowSuggestions(Boolean(search.trim()))}
          />
        </label>
        <button type="button" className="secondary reset-search-button" onClick={resetSearch} disabled={!search}>
          Réinitialiser
        </button>
        {articleSuggestions.length > 0 && (
          <div className="suggestions">
            {articleSuggestions.map((article) => (
              <button key={article.id} type="button" onMouseDown={(event) => event.preventDefault()} onClick={() => selectSuggestion(article)}>
                {article.nomAffichage || article.nom}
              </button>
            ))}
          </div>
        )}
      </div>

      <table>
        <thead>
          <tr>
            <th>Code</th>
            <th>Nom</th>
            <th>Marque</th>
            <th>Catégorie</th>
            <th>Unité de stock</th>
            <th>Quantité par unité</th>
            <th>Poids</th>
            <th>Dimensions</th>
            {admin && <th>Statut</th>}
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {filteredArticles.map((article) => (
            <tr key={article.id}>
              <td>{article.codeArticle}</td>
              <td>{article.nomAffichage || article.nom}</td>
              <td>{article.marque || "-"}</td>
              <td>{getCategorieLibelle(article)}</td>
              <td>{getUniteLibelle(article.uniteStockId, article.uniteStockLibelle)}</td>
              <td>{article.quantiteParUnite || "-"}</td>
              <td>{formatMeasure(article.poids, article.unitePoids)}</td>
              <td>{formatDimensions(article)}</td>
              {admin && <td>{getStatusLabel(article)}</td>}
              <td className="row-actions">
                {canUpdate && <button type="button" onClick={() => startEdit(article)}>Modifier</button>}
                {canDelete && <button type="button" className="danger" onClick={() => handleDelete(article)}>Supprimer</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}

function normalizeSearch(value) {
  return (value || "").trim().toLowerCase();
}

function toNumberOrNull(value) {
  if (value === null || value === undefined || value === "") {
    return null;
  }

  return Number(value);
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

function validateArticleForm(form) {
  if (!form.nom.trim()) {
    return "Nom obligatoire";
  }

  if (!form.uniteStockId) {
    return "Veuillez sélectionner une unité de stock";
  }

  if (form.quantiteParUnite === "" || Number.isNaN(Number(form.quantiteParUnite)) || Number(form.quantiteParUnite) <= 0) {
    return "Quantité par unité doit être > 0";
  }

  const positiveFields = [
    ["poids", "Poids"],
    ["longueur", "Longueur"],
    ["largeur", "Largeur"],
    ["hauteur", "Hauteur"],
    ["epaisseur", "Épaisseur"]
  ];

  for (const [field, label] of positiveFields) {
    if (form[field] !== "" && (Number.isNaN(Number(form[field])) || Number(form[field]) <= 0)) {
      return `${label} doit être positif`;
    }
  }

  if (form.poids !== "" && !form.unitePoids) {
    return "Veuillez sélectionner l’unité du poids";
  }

  if ([form.longueur, form.largeur, form.hauteur, form.epaisseur].some((value) => value !== "") && !form.uniteDimension) {
    return "Veuillez sélectionner l’unité de dimension";
  }

  return "";
}

function getArticleSaveErrorMessage(error, editing) {
  const prefix = editing ? "Erreur lors de la modification de l’article" : "Erreur lors de la création de l’article";

  if (error?.message) {
    if (normalizeSearch(error.message).includes("code barre existe")) {
      return "Ce code-barres est déjà utilisé par un autre article.";
    }

    return `${prefix} : ${error.message}`;
  }

  return prefix;
}

function formatConditionnementUniteDetail(unite) {
  const libelle = normalizeSearch(unite.libelle);

  if (libelle === "litre") return "L";
  if (libelle === "kilogramme") return "kg";
  if (libelle === "gramme") return "g";
  if (libelle === "tonne") return "t";
  if (libelle === "metre" || libelle === "mètre") return "m";
  if (libelle === "centimetre" || libelle === "centimètre") return "cm";
  if (libelle === "millimetre" || libelle === "millimètre") return "mm";
  if (libelle === "unite" || libelle === "unité") return "unités";

  return unite.code || unite.libelle;
}

function articleMatchesSearch(article, search, categorieLibelle) {
  return [
    article.codeArticle,
    article.nom,
    article.nomAffichage,
    article.codeBarre,
    categorieLibelle
  ].some((value) => normalizeSearch(value).includes(search));
}

function getUniqueArticleSuggestions(articles) {
  const names = new Set();
  const suggestions = [];

  for (const article of articles) {
    const normalizedName = normalizeSearch(article.nomAffichage || article.nom);

    if (!normalizedName || names.has(normalizedName)) {
      continue;
    }

    names.add(normalizedName);
    suggestions.push(article);

    if (suggestions.length === 5) {
      break;
    }
  }

  return suggestions;
}
