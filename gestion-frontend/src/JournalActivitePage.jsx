import { useEffect, useState } from "react";
import { apiClient } from "./apiClient";

const initialFilters = {
  dateDebut: "",
  dateFin: "",
  module: "",
  action: "",
  agentId: "",
  succursaleId: "",
  statut: "",
  niveau: "",
  referenceCible: ""
};

function formatDateTimeFr(value) {
  if (!value) return "";
  const text = String(value);
  const date = new Date(text);
  if (Number.isNaN(date.getTime())) return text;

  const day = String(date.getDate()).padStart(2, "0");
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const year = date.getFullYear();
  const hours = String(date.getHours()).padStart(2, "0");
  const minutes = String(date.getMinutes()).padStart(2, "0");
  return `${day}-${month}-${year} ${hours}:${minutes}`;
}

function formatJson(value) {
  if (!value) return "Aucune donnée";
  try {
    return JSON.stringify(JSON.parse(value), null, 2);
  } catch {
    return value;
  }
}

export default function JournalActivitePage() {
  const [filters, setFilters] = useState(initialFilters);
  const [page, setPage] = useState(0);
  const [journalPage, setJournalPage] = useState({ content: [], totalPages: 0, number: 0 });
  const [modules, setModules] = useState([]);
  const [actions, setActions] = useState([]);
  const [selectedDetail, setSelectedDetail] = useState(null);
  const [loading, setLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  useEffect(() => {
    loadMetadata();
  }, []);

  useEffect(() => {
    loadJournal();
  }, [page]);

  async function loadMetadata() {
    try {
      const [loadedModules, loadedActions] = await Promise.all([
        apiClient.getJournalModules(),
        apiClient.getJournalActions()
      ]);
      setModules(loadedModules || []);
      setActions(loadedActions || []);
    } catch (error) {
      console.error(error);
    }
  }

  async function loadJournal(nextPage = page, nextFilters = filters) {
    setLoading(true);
    setErrorMessage("");
    try {
      const response = await apiClient.getJournalActivite({ ...nextFilters, page: nextPage, size: 20 });
      if (Array.isArray(response)) {
        setJournalPage({ content: response, totalPages: 1, number: 0 });
        setPage(0);
      } else {
        setJournalPage({
          content: response?.content || [],
          totalPages: response?.totalPages || 0,
          number: response?.number || 0
        });
        setPage(response?.number || 0);
      }
    } catch (error) {
      console.error(error);
      setErrorMessage(`Erreur lors du chargement du journal : ${error.message}`);
    } finally {
      setLoading(false);
    }
  }

  async function loadDetail(id) {
    setErrorMessage("");
    try {
      const detail = await apiClient.getJournalActiviteDetail(id);
      setSelectedDetail(detail);
    } catch (error) {
      console.error(error);
      setErrorMessage(`Erreur lors du chargement du journal : ${error.message}`);
    }
  }

  function handleFilterChange(event) {
    const { name, value } = event.target;
    setFilters((current) => ({ ...current, [name]: value }));
  }

  function handleSubmit(event) {
    event.preventDefault();
    setSelectedDetail(null);
    setPage(0);
    loadJournal(0);
  }

  function handleReset() {
    setFilters(initialFilters);
    setSelectedDetail(null);
    setPage(0);
    loadJournal(0, initialFilters);
  }

  return (
    <div className="page-section">
      <form className="form-grid" onSubmit={handleSubmit}>
        <label>
          Date début
          <input type="date" name="dateDebut" value={filters.dateDebut} onChange={handleFilterChange} />
        </label>

        <label>
          Date fin
          <input type="date" name="dateFin" value={filters.dateFin} onChange={handleFilterChange} />
        </label>

        <label>
          Module
          <select name="module" value={filters.module} onChange={handleFilterChange}>
            <option value="">Tous</option>
            {modules.map((module) => <option key={module} value={module}>{module}</option>)}
          </select>
        </label>

        <label>
          Action
          <select name="action" value={filters.action} onChange={handleFilterChange}>
            <option value="">Toutes</option>
            {actions.map((action) => <option key={action} value={action}>{action}</option>)}
          </select>
        </label>

        <label>
          Statut
          <select name="statut" value={filters.statut} onChange={handleFilterChange}>
            <option value="">Tous</option>
            <option value="SUCCES">SUCCES</option>
            <option value="ECHEC">ECHEC</option>
          </select>
        </label>

        <label>
          Niveau
          <select name="niveau" value={filters.niveau} onChange={handleFilterChange}>
            <option value="">Tous</option>
            <option value="INFO">INFO</option>
            <option value="WARNING">WARNING</option>
            <option value="ERROR">ERROR</option>
          </select>
        </label>

        <label>
          Agent
          <input name="agentId" value={filters.agentId} onChange={handleFilterChange} placeholder="ID agent" />
        </label>

        <label>
          Succursale
          <input name="succursaleId" value={filters.succursaleId} onChange={handleFilterChange} placeholder="ID succursale" />
        </label>

        <label>
          Référence
          <input name="referenceCible" value={filters.referenceCible} onChange={handleFilterChange} placeholder="Référence" />
        </label>

        <div className="form-actions">
          <button type="submit" disabled={loading}>Filtrer</button>
          <button type="button" className="secondary" onClick={handleReset} disabled={loading}>Réinitialiser</button>
        </div>
      </form>

      {errorMessage && <p className="error">{errorMessage}</p>}

      <div className="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>Date</th>
              <th>Agent</th>
              <th>Succursale</th>
              <th>Module</th>
              <th>Action</th>
              <th>Référence</th>
              <th>Description</th>
              <th>Statut</th>
              <th>Niveau</th>
              <th>Détails</th>
            </tr>
          </thead>
          <tbody>
            {journalPage.content?.map((journal) => (
              <tr key={journal.id}>
                <td>{formatDateTimeFr(journal.dateAction)}</td>
                <td>{journal.nomUtilisateur || "-"}</td>
                <td>{journal.succursaleNom || "-"}</td>
                <td>{journal.module || "-"}</td>
                <td>{journal.action || "-"}</td>
                <td>{journal.referenceCible || "-"}</td>
                <td>{journal.description || "-"}</td>
                <td><span className={`badge ${journal.statut === "ECHEC" ? "badge-danger" : "badge-success"}`}>{journal.statut}</span></td>
                <td><span className={`badge ${journal.niveau === "ERROR" ? "badge-danger" : journal.niveau === "WARNING" ? "badge-warning" : "badge-info"}`}>{journal.niveau}</span></td>
                <td>
                  <button type="button" className="secondary compact-button" onClick={() => loadDetail(journal.id)}>
                    Détails
                  </button>
                </td>
              </tr>
            ))}

            {!loading && journalPage.content?.length === 0 && (
              <tr>
                <td colSpan="10">Aucune activité trouvée</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      <div className="pagination-actions">
        <button type="button" className="secondary" disabled={loading || page <= 0} onClick={() => setPage((current) => Math.max(current - 1, 0))}>
          Précédent
        </button>
        <span>Page {page + 1} / {Math.max(journalPage.totalPages || 1, 1)}</span>
        <button type="button" className="secondary" disabled={loading || page + 1 >= (journalPage.totalPages || 1)} onClick={() => setPage((current) => current + 1)}>
          Suivant
        </button>
      </div>

      {selectedDetail && (
        <section className="detail-panel">
          <div className="section-header">
            <h3>Détails de l’activité</h3>
            <button type="button" className="secondary compact-button" onClick={() => setSelectedDetail(null)}>Fermer</button>
          </div>

          <div className="detail-grid">
            <div><strong>Adresse IP</strong><span>{selectedDetail.adresseIp || "-"}</span></div>
            <div><strong>User agent</strong><span>{selectedDetail.userAgent || "-"}</span></div>
            <div><strong>Session</strong><span>{selectedDetail.sessionId || "-"}</span></div>
          </div>

          <div className="json-grid">
            <JsonBlock title="Ancienne valeur" value={selectedDetail.ancienneValeur} />
            <JsonBlock title="Nouvelle valeur" value={selectedDetail.nouvelleValeur} />
            <JsonBlock title="Données complémentaires" value={selectedDetail.data} />
          </div>
        </section>
      )}
    </div>
  );
}

function JsonBlock({ title, value }) {
  return (
    <div className="json-block">
      <h4>{title}</h4>
      <pre>{formatJson(value)}</pre>
    </div>
  );
}
