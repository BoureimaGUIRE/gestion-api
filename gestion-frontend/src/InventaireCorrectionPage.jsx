import { useEffect, useState } from "react";
import { apiClient } from "./apiClient";

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

export default function InventaireCorrectionPage({ auth }) {
  const [corrections, setCorrections] = useState([]);
  const [selectedCorrection, setSelectedCorrection] = useState(null);
  const [statut, setStatut] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const canRead = hasPermission(auth, "INVENTAIRE_READ");
  const canValidate = hasPermission(auth, "INVENTAIRE_VALIDATE");
  const canApplyEcarts = hasPermission(auth, "INVENTAIRE_APPLY_ECARTS");
  const canTreat = canValidate || canApplyEcarts;

  async function loadCorrections() {
    if (!canRead) return;
    setLoading(true);
    setError("");
    try {
      setCorrections(await apiClient.getInventaireCorrections(statut));
    } catch {
      setError("Erreur lors du chargement des corrections");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadCorrections();
  }, [canRead, statut]);

  async function loadDetail(correction) {
    setError("");
    try {
      setSelectedCorrection(await apiClient.getInventaireCorrection(correction.id));
    } catch {
      setError("Erreur lors du chargement de la correction");
    }
  }

  async function handleValider(correction) {
    const commentaireTraitement = window.prompt("Commentaire de traitement", "") || "";
    try {
      const response = await apiClient.validerInventaireCorrection(correction.id, { commentaireTraitement });
      setSuccess("Correction validée avec succès");
      setSelectedCorrection(response);
      await loadCorrections();
    } catch (err) {
      setError(err.message || "Erreur lors de la validation de la correction");
    }
  }

  async function handleRejeter(correction) {
    const commentaireTraitement = window.prompt("Commentaire de traitement", "") || "";
    try {
      const response = await apiClient.rejeterInventaireCorrection(correction.id, { commentaireTraitement });
      setSuccess("Correction rejetée avec succès");
      setSelectedCorrection(response);
      await loadCorrections();
    } catch (err) {
      setError(err.message || "Erreur lors du rejet de la correction");
    }
  }

  if (!canRead) return <p>Permission INVENTAIRE_READ requise.</p>;

  return (
    <section className="crud-page">
      <div className="search-panel">
        <label>
          Statut
          <select value={statut} onChange={(event) => setStatut(event.target.value)}>
            <option value="">Tous</option>
            <option value="EN_ATTENTE">En attente</option>
            <option value="VALIDEE">Validée</option>
            <option value="REJETEE">Rejetée</option>
          </select>
        </label>
      </div>

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}
      {loading && <p>Chargement...</p>}

      <table>
        <thead>
          <tr>
            <th>Inventaire</th>
            <th>Date inventaire</th>
            <th>Motif</th>
            <th>Demandé par</th>
            <th>Date demande</th>
            <th>Priorité</th>
            <th>Statut</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {corrections.map((correction) => (
            <tr key={correction.id}>
              <td>{correction.inventaireId}</td>
              <td>{formatDateFr(correction.dateInventaire)}</td>
              <td>{correction.motif}</td>
              <td>{correction.demandeParNom || "-"}</td>
              <td>{formatDateFr(correction.dateDemande)}</td>
              <td>{formatPriorite(correction.priorite)}</td>
              <td>{formatStatut(correction.statut)}</td>
              <td className="row-actions">
                <button type="button" onClick={() => loadDetail(correction)}>Voir détail</button>
                {canTreat && correction.statut === "EN_ATTENTE" && <button type="button" onClick={() => handleValider(correction)}>Valider</button>}
                {canValidate && correction.statut === "EN_ATTENTE" && <button type="button" className="secondary" onClick={() => handleRejeter(correction)}>Rejeter</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {selectedCorrection && (
        <section className="history-section">
          <h3>Correction d'inventaire</h3>
          <div className="session-agent">
            <strong>{formatStatut(selectedCorrection.statut)}</strong>
            <span>Motif de correction : {selectedCorrection.motif}</span>
            <span>Type : {selectedCorrection.typeCorrection || "-"}</span>
            <span>Priorité : {formatPriorite(selectedCorrection.priorite)}</span>
            <span>Commentaire de traitement : {selectedCorrection.commentaireTraitement || "-"}</span>
          </div>
          <table>
            <thead>
              <tr>
                <th>Article</th>
                <th>Quantité théorique</th>
                <th>Quantité physique avant</th>
                <th>Quantité physique après</th>
                <th>Écart avant</th>
                <th>Écart après</th>
                <th>Commentaire ligne</th>
              </tr>
            </thead>
            <tbody>
              {selectedCorrection.lignes?.map((ligne) => (
                <tr key={ligne.id}>
                  <td><strong>{ligne.articleNomAffichage}</strong><small>{ligne.articleCode}</small></td>
                  <td>{formatNumber(ligne.quantiteTheorique)}</td>
                  <td>{formatNumber(ligne.quantitePhysiqueAvant)}</td>
                  <td>{formatNumber(ligne.quantitePhysiqueApres)}</td>
                  <td>{formatNumber(ligne.ecartAvant)}</td>
                  <td>{formatNumber(ligne.ecartApres)}</td>
                  <td>{ligne.commentaire || "-"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
    </section>
  );
}

function formatStatut(statut) {
  if (statut === "EN_ATTENTE") return "En attente";
  if (statut === "VALIDEE") return "Validée";
  if (statut === "REJETEE") return "Rejetée";
  return statut || "-";
}

function formatPriorite(priorite) {
  if (priorite === "HAUTE") return "Haute";
  return "Normale";
}

function formatNumber(value) {
  if (value === null || value === undefined || value === "") return "-";
  return Number(value).toLocaleString("fr-FR");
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
