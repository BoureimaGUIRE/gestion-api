import { useEffect, useMemo, useRef, useState } from "react";
import { apiClient } from "./apiClient";

function formatMoney(value) {
  if (value === null || value === undefined) return "-";
  return `${Number(value || 0).toLocaleString("fr-FR", { maximumFractionDigits: 0 })} F CFA`;
}

function formatQuantity(value) {
  return Number(value || 0).toLocaleString("fr-FR", { maximumFractionDigits: 3 });
}

function formatStatut(statut) {
  const labels = {
    NORMAL: "Normal",
    ALERTE: "Alerte",
    RUPTURE: "Rupture"
  };
  return labels[statut] || statut || "-";
}

function csvValue(value) {
  const text = value === null || value === undefined ? "" : String(value);
  return `"${text.replaceAll('"', '""')}"`;
}

export default function StockReportPage() {
  const [articleSearch, setArticleSearch] = useState("");
  const [categorieId, setCategorieId] = useState("");
  const [statutStock, setStatutStock] = useState("TOUS");
  const [afficherAlertesSeulement, setAfficherAlertesSeulement] = useState(false);
  const [showArticleSuggestions, setShowArticleSuggestions] = useState(false);
  const [selectedSuggestionIndex, setSelectedSuggestionIndex] = useState(-1);
  const [allStockRows, setAllStockRows] = useState([]);
  const [stockRows, setStockRows] = useState([]);
  const [categories, setCategories] = useState([]);
  const [report, setReport] = useState({ lignes: [] });
  const [loading, setLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");
  const articleSearchRef = useRef(null);

  useEffect(() => {
    loadCategories();
    loadStockReport({
      articleSearch: "",
      categorieId: "",
      statutStock: "TOUS",
      afficherAlertesSeulement: false,
      refreshAllRows: true
    });
  }, []);

  const lignes = stockRows;

  const categorieOptions = useMemo(() => categories.filter((categorie) => categorie.actif !== false), [categories]);
  const articleSuggestions = useMemo(() => getArticleSuggestions(), [articleSearch, allStockRows]);

  useEffect(() => {
    function handleDocumentMouseDown(event) {
      if (articleSearchRef.current && !articleSearchRef.current.contains(event.target)) {
        setShowArticleSuggestions(false);
        setSelectedSuggestionIndex(-1);
      }
    }

    document.addEventListener("mousedown", handleDocumentMouseDown);
    return () => document.removeEventListener("mousedown", handleDocumentMouseDown);
  }, []);

  async function loadCategories() {
    try {
      setCategories(await apiClient.getCategories(false));
    } catch (error) {
      console.error(error);
    }
  }

  function currentFilters() {
    return {
      articleSearch,
      categorieId,
      statutStock,
      afficherAlertesSeulement
    };
  }

  function buildStockReportUrl(filters) {
    const params = new URLSearchParams();

    if (filters.articleSearch && filters.articleSearch.trim() !== "") {
      params.append("articleSearch", filters.articleSearch.trim());
    }

    if (filters.categorieId) {
      params.append("categorieId", filters.categorieId);
    }

    if (filters.statutStock && filters.statutStock !== "TOUS") {
      params.append("statutStock", filters.statutStock);
    }

    if (filters.afficherAlertesSeulement) {
      params.append("afficherAlertesSeulement", "true");
    }

    const query = params.toString();
    return query ? `/api/reports/stock?${query}` : "/api/reports/stock";
  }

  function normalizeReportData(data) {
    if (Array.isArray(data)) {
      return {
        reportData: { lignes: data },
        rows: data
      };
    }

    return {
      reportData: data || { lignes: [] },
      rows: data?.lignes || []
    };
  }

  async function loadStockReport(options = {}) {
    if (options?.preventDefault) {
      options.preventDefault();
    }

    const nextFilters = options && !options.preventDefault ? { ...currentFilters(), ...options } : currentFilters();
    const searchValue = options.articleSearchOverride !== undefined ? options.articleSearchOverride : nextFilters.articleSearch;
    const filtersForUrl = { ...nextFilters, articleSearch: searchValue };
    const url = buildStockReportUrl(filtersForUrl);
    console.log("URL état stock :", url);

    setLoading(true);
    setErrorMessage("");
    try {
      const data = await apiClient.getStockReportUrl(url);
      const { reportData, rows } = normalizeReportData(data);
      setReport(Array.isArray(data) ? { lignes: rows } : { ...reportData, lignes: rows });
      setStockRows(rows);
      if (options.refreshAllRows || allStockRows.length === 0 && (!searchValue || searchValue.trim() === "")) {
        setAllStockRows(rows);
      }
    } catch (error) {
      console.error(error);
      setErrorMessage("Erreur lors du chargement de l’état du stock");
    } finally {
      setLoading(false);
    }
  }

  function normalizeText(value) {
    return String(value || "")
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "")
      .toLowerCase()
      .trim();
  }

  function getArticleSuggestions() {
    const search = normalizeText(articleSearch);
    if (search.length < 1) {
      return [];
    }

    return allStockRows
      .filter((item) => {
        const values = [
          item.codeArticle,
          item.nomArticle,
          item.articleNomAffichage,
          item.marque,
          item.categorie,
          item.codeBarre,
          item.uniteStock,
          item.uniteDetail
        ];
        return values.some((value) => normalizeText(value).includes(search));
      })
      .slice(0, 8);
  }

  function handleArticleSearchChange(event) {
    setArticleSearch(event.target.value);
    setShowArticleSuggestions(event.target.value.trim().length > 0);
    setSelectedSuggestionIndex(-1);
  }

  function handleSearchKeyDown(event) {
    if (event.key === "ArrowDown" && articleSuggestions.length > 0) {
      event.preventDefault();
      setShowArticleSuggestions(true);
      setSelectedSuggestionIndex((current) => Math.min(current + 1, articleSuggestions.length - 1));
      return;
    }

    if (event.key === "ArrowUp" && articleSuggestions.length > 0) {
      event.preventDefault();
      setSelectedSuggestionIndex((current) => Math.max(current - 1, 0));
      return;
    }

    if (event.key === "Enter") {
      event.preventDefault();
      if (showArticleSuggestions && selectedSuggestionIndex >= 0 && articleSuggestions[selectedSuggestionIndex]) {
        handleSelectArticleSuggestion(articleSuggestions[selectedSuggestionIndex]);
        return;
      }
      setShowArticleSuggestions(false);
      setSelectedSuggestionIndex(-1);
      loadStockReport({ articleSearchOverride: articleSearch });
      return;
    }

    if (event.key === "Escape") {
      setShowArticleSuggestions(false);
      setSelectedSuggestionIndex(-1);
    }
  }

  function handleSelectArticleSuggestion(item) {
    const selectedValue = item.articleNomAffichage || item.nomArticle || item.codeArticle || "";
    setArticleSearch(selectedValue);
    setShowArticleSuggestions(false);
    setSelectedSuggestionIndex(-1);
    loadStockReport({ articleSearch: selectedValue, articleSearchOverride: selectedValue });
  }

  function handleReset() {
    const resetFilters = {
      articleSearch: "",
      categorieId: "",
      statutStock: "TOUS",
      afficherAlertesSeulement: false
    };
    setArticleSearch(resetFilters.articleSearch);
    setCategorieId(resetFilters.categorieId);
    setStatutStock(resetFilters.statutStock);
    setAfficherAlertesSeulement(resetFilters.afficherAlertesSeulement);
    setShowArticleSuggestions(false);
    setSelectedSuggestionIndex(-1);
    loadStockReport({ ...resetFilters, articleSearchOverride: "", refreshAllRows: true });
  }

  function exportCsv() {
    const header = [
      "Code",
      "Article",
      "Marque",
      "Catégorie",
      "Unité",
      "Quantité",
      "Seuil",
      "Statut",
      "Prix achat",
      "Prix vente",
      "Valeur achat",
      "Valeur vente"
    ];
    const rows = lignes.map((ligne) => [
      ligne.codeArticle,
      ligne.nomArticle,
      ligne.marque,
      ligne.categorie,
      ligne.uniteStock,
      ligne.quantite,
      ligne.seuilAlerte,
      formatStatut(ligne.statutStock),
      ligne.prixAchatCourant,
      ligne.prixVenteCourant,
      ligne.valeurStockAchat,
      ligne.valeurStockVente
    ]);
    const csv = "\uFEFF" + [header, ...rows].map((row) => row.map(csvValue).join(";")).join("\n");
    const blob = new Blob([csv], { type: "text/csv;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    const now = new Date();
    const yyyy = now.getFullYear();
    const mm = String(now.getMonth() + 1).padStart(2, "0");
    const dd = String(now.getDate()).padStart(2, "0");
    link.href = url;
    link.download = `etat_stock_${yyyy}${mm}${dd}.csv`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(url);
  }

  return (
    <div className="report-page">
      <form className="form-grid report-filters" onSubmit={loadStockReport}>
        <div className="report-filter-row report-filter-main">
        <label className="autocomplete-wrapper article-autocomplete stock-report-autocomplete" ref={articleSearchRef}>
          Recherche article
          <div className="search-input-shell">
            <input
              value={articleSearch}
              onChange={handleArticleSearchChange}
              onFocus={() => setShowArticleSuggestions(articleSearch.trim().length > 0)}
              onKeyDown={handleSearchKeyDown}
              placeholder="Rechercher par code, article, marque, catégorie ou code-barres"
            />
          </div>
          {showArticleSuggestions && articleSuggestions.length > 0 && (
            <div className="autocomplete-list">
              {articleSuggestions.map((item, index) => (
                <button
                  type="button"
                  key={`${item.stockId || item.articleId || item.codeArticle}-${index}`}
                  className={`autocomplete-item ${index === selectedSuggestionIndex ? "active" : ""}`}
                  onMouseDown={(event) => {
                    event.preventDefault();
                    handleSelectArticleSuggestion(item);
                  }}
                >
                  <span>{formatArticleSuggestionTitle(item)}</span>
                  <small>{formatArticleSuggestionDetails(item)}</small>
                </button>
              ))}
            </div>
          )}
        </label>

        <label>
          Catégorie
          <select value={categorieId} onChange={(e) => setCategorieId(e.target.value)}>
            <option value="">Toutes</option>
            {categorieOptions.map((categorie) => (
              <option key={categorie.id} value={categorie.id}>{categorie.libelle}</option>
            ))}
          </select>
        </label>

        <label>
          Statut stock
          <select value={statutStock} onChange={(e) => setStatutStock(e.target.value)} disabled={afficherAlertesSeulement}>
            <option value="TOUS">Tous</option>
            <option value="NORMAL">Normal</option>
            <option value="ALERTE">Alerte</option>
            <option value="RUPTURE">Rupture</option>
          </select>
        </label>

        </div>

        <div className="report-filter-row report-filter-controls">
        <label className="checkbox-row report-checkbox">
          <input
            type="checkbox"
            checked={afficherAlertesSeulement}
            onChange={(e) => setAfficherAlertesSeulement(e.target.checked)}
          />
          Afficher uniquement les alertes
        </label>

        <div className="form-actions report-actions">
          <button type="button" className="report-primary-button" onClick={loadStockReport} disabled={loading}>Filtrer</button>
          <button type="button" className="secondary" onClick={handleReset} disabled={loading}>Réinitialiser</button>
          <button type="button" className="secondary report-export-button" onClick={exportCsv} disabled={loading || lignes.length === 0}>Exporter CSV</button>
        </div>
        </div>
      </form>

      {errorMessage && <p className="error">{errorMessage}</p>}

      <section className="dashboard-kpis">
        <KpiCard title="Articles en stock" value={report?.totalArticles || 0} />
        <KpiCard title="Quantité totale" value={formatQuantity(report?.totalQuantite)} />
        <KpiCard title="Valeur achat" value={formatMoney(report?.totalValeurAchat)} />
        <KpiCard title="Valeur vente" value={formatMoney(report?.totalValeurVente)} />
        <KpiCard title="Alertes" value={report?.totalAlertes || 0} tone={(report?.totalAlertes || 0) > 0 ? "warning" : ""} />
        <KpiCard title="Ruptures" value={report?.totalRuptures || 0} tone={(report?.totalRuptures || 0) > 0 ? "danger" : ""} />
      </section>

      <section className="dashboard-section">
        <h3>État du stock</h3>
        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Code</th>
                <th>Article</th>
                <th>Marque</th>
                <th>Catégorie</th>
                <th>Unité</th>
                <th>Quantité</th>
                <th>Seuil</th>
                <th>Statut</th>
                <th>Prix achat</th>
                <th>Prix vente</th>
                <th>Valeur achat</th>
                <th>Valeur vente</th>
              </tr>
            </thead>
            <tbody>
              {lignes.map((ligne) => (
                <tr key={ligne.stockId}>
                  <td>{ligne.codeArticle || "-"}</td>
                  <td>{ligne.nomArticle || "-"}</td>
                  <td>{ligne.marque || "-"}</td>
                  <td>{ligne.categorie || "-"}</td>
                  <td>{ligne.uniteStock || "-"}</td>
                  <td>{formatQuantity(ligne.quantite)}</td>
                  <td>{formatQuantity(ligne.seuilAlerte)}</td>
                  <td><StockStatusBadge statut={ligne.statutStock} /></td>
                  <td>{formatMoney(ligne.prixAchatCourant)}</td>
                  <td>{formatMoney(ligne.prixVenteCourant)}</td>
                  <td>{formatMoney(ligne.valeurStockAchat)}</td>
                  <td>{formatMoney(ligne.valeurStockVente)}</td>
                </tr>
              ))}

              {!loading && lignes.length === 0 && (
                <tr>
                  <td colSpan="12">Aucun article en stock</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}

function formatArticleSuggestionTitle(item) {
  const code = item.codeArticle || "-";
  const name = item.articleNomAffichage || item.nomArticle || "-";
  return `${code} — ${name}`;
}

function formatArticleSuggestionDetails(item) {
  const parts = [];
  if (item.marque) parts.push(item.marque);
  if (item.categorie) parts.push(item.categorie);
  parts.push(`Stock : ${formatQuantity(item.quantite)}`);
  return parts.join(" — ");
}

function KpiCard({ title, value, tone = "" }) {
  return (
    <article className={`kpi-card ${tone ? `kpi-${tone}` : ""}`}>
      <span>{title}</span>
      <strong>{value}</strong>
    </article>
  );
}

function StockStatusBadge({ statut }) {
  const className = statut === "RUPTURE" ? "badge-danger" : statut === "ALERTE" ? "badge-warning" : "badge-success";
  return <span className={`badge ${className}`}>{formatStatut(statut)}</span>;
}
