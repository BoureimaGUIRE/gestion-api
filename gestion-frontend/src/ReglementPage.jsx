import { useEffect, useMemo, useState } from "react";
import { apiClient } from "./apiClient";

const EMPTY_FORM = {
  operationFinanciereId: "",
  typeReglement: "ENCAISSEMENT_CLIENT",
  modePaiement: "ESPECES",
  montant: "",
  referencePaiement: "",
  commentaire: ""
};

function hasPermission(auth, permission) {
  return auth?.permissions?.includes(permission);
}

export default function ReglementPage({ auth }) {
  const [reglements, setReglements] = useState([]);
  const [operations, setOperations] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [selectedOperation, setSelectedOperation] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const canRead = hasPermission(auth, "REGLEMENT_READ");
  const canCreate = hasPermission(auth, "REGLEMENT_CREATE");
  const selectedOperationFromForm = useMemo(
    () => operations.find((operation) => Number(operation.id) === Number(form.operationFinanciereId)) || selectedOperation,
    [operations, form.operationFinanciereId, selectedOperation]
  );

  async function loadData() {
    if (!canRead) return;
    setLoading(true);
    setError("");
    try {
      const [operationsResponse, reglementsResponse] = await Promise.all([
        apiClient.getReglementOperationsEnCours(),
        apiClient.getReglements()
      ]);
      setOperations(operationsResponse);
      setReglements(reglementsResponse);
    } catch (err) {
      console.error("Erreur lors du chargement des opérations", err);
      setError("Erreur lors du chargement des opérations");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, [canRead]);

  function updateField(name, value) {
    setForm((current) => ({ ...current, [name]: value }));
    if (name === "operationFinanciereId") {
      const operation = operations.find((item) => Number(item.id) === Number(value));
      setSelectedOperation(operation || null);
      if (operation) {
        setForm((current) => ({ ...current, operationFinanciereId: value, typeReglement: getTypeReglementForOperation(operation) }));
      }
    }
  }

  function selectOperation(operation) {
    setSelectedOperation(operation);
    setForm((current) => ({
      ...current,
      operationFinanciereId: String(operation.id),
      typeReglement: getTypeReglementForOperation(operation),
      montant: ""
    }));
    setError("");
    setSuccess("");
  }

  function validateForm() {
    if (!form.operationFinanciereId) return "Veuillez sélectionner une opération";
    if (!isValidPositive(form.montant)) return "Le montant du règlement doit être supérieur à zéro";
    if (selectedOperationFromForm && Number(form.montant) > Number(selectedOperationFromForm.solde)) return "Le montant ne peut pas dépasser le solde";
    return "";
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const validationMessage = validateForm();
    if (validationMessage) {
      setSuccess("");
      setError(validationMessage);
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await apiClient.createReglement({
        operationFinanciereId: Number(form.operationFinanciereId),
        typeReglement: form.typeReglement,
        modePaiement: form.modePaiement,
        montant: Number(form.montant),
        referencePaiement: normalizeOptionalText(form.referencePaiement),
        commentaire: normalizeOptionalText(form.commentaire)
      });
      setForm(EMPTY_FORM);
      setSelectedOperation(null);
      setSuccess("Règlement enregistré avec succès");
      await loadData();
    } catch (err) {
      setError(err.message || "Erreur lors de l'enregistrement du règlement");
    } finally {
      setLoading(false);
    }
  }

  if (!canRead) return <p>Permission REGLEMENT_READ requise.</p>;

  return (
    <section className="crud-page reglement-page">
      <section className="history-section">
        <h3>Opérations en cours</h3>
        <table>
          <thead>
            <tr>
              <th>Référence</th>
              <th>Type</th>
              <th>Partenaire</th>
              <th>Montant initial</th>
              <th>Solde</th>
              <th>Date</th>
              <th>Statut</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {operations.map((operation) => (
              <tr key={operation.id}>
                <td>{operation.reference || "-"}</td>
                <td>{operation.typeOperationLibelle || formatTypeOperation(operation.typeOperation)}</td>
                <td>{operation.partenaireNom || "-"}</td>
                <td>{formatMoney(operation.montant)}</td>
                <td>{formatMoney(operation.solde)}</td>
                <td>{formatDateFr(operation.dateOperation)}</td>
                <td><span className="status-badge status-muted">{operation.statutLibelle || formatStatut(operation.statut)}</span></td>
                <td className="row-actions">
                  <button type="button" onClick={() => selectOperation(operation)}>Régler</button>
                </td>
              </tr>
            ))}
            {operations.length === 0 && (
              <tr><td colSpan="8">Aucune opération en cours</td></tr>
            )}
          </tbody>
        </table>
      </section>

      {canCreate && (
        <form className="crud-form reglement-form" onSubmit={handleSubmit}>
          <h3>Nouveau règlement</h3>
          <label className="span-2">
            Opération financière
            <select value={form.operationFinanciereId} onChange={(event) => updateField("operationFinanciereId", event.target.value)} required>
              <option value="">Sélectionner une opération</option>
              {operations.map((operation) => (
                <option key={operation.id} value={operation.id}>
                  {operation.reference || "-"} - {operation.partenaireNom || "-"} - Solde {formatMoney(operation.solde)}
                </option>
              ))}
            </select>
          </label>

          <label>
            Type règlement
            <select value={form.typeReglement} onChange={(event) => updateField("typeReglement", event.target.value)}>
              <option value="ENCAISSEMENT_CLIENT">Encaissement client</option>
              <option value="PAIEMENT_FOURNISSEUR">Paiement fournisseur</option>
            </select>
          </label>

          <label>
            Mode paiement
            <select value={form.modePaiement} onChange={(event) => updateField("modePaiement", event.target.value)}>
              <option value="ESPECES">Espèces</option>
              <option value="MOBILE_MONEY">Mobile Money</option>
              <option value="CHEQUE">Chèque</option>
              <option value="VIREMENT">Virement</option>
            </select>
          </label>

          <label>
            Montant
            <input type="number" min="0.01" step="any" value={form.montant} onChange={(event) => updateField("montant", event.target.value)} required />
          </label>

          <label>
            Référence paiement
            <input value={form.referencePaiement} onChange={(event) => updateField("referencePaiement", event.target.value)} />
          </label>

          <label className="span-2">
            Commentaire
            <input value={form.commentaire} onChange={(event) => updateField("commentaire", event.target.value)} />
          </label>

          {selectedOperationFromForm && (
            <div className="session-agent span-2">
              <strong>Solde restant : {formatMoney(selectedOperationFromForm.solde)}</strong>
              <span>{selectedOperationFromForm.reference || "-"} - {selectedOperationFromForm.partenaireNom || "-"}</span>
            </div>
          )}

          <div className="form-actions">
            <button type="submit" disabled={loading}>Enregistrer le règlement</button>
          </div>
        </form>
      )}

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}
      {loading && <p>Chargement...</p>}

      <section className="history-section">
        <h3>Historique des règlements</h3>
        <table>
          <thead>
            <tr>
              <th>Code</th>
              <th>Date</th>
              <th>Type</th>
              <th>Partenaire</th>
              <th>Montant</th>
              <th>Mode paiement</th>
              <th>Référence paiement</th>
              <th>Agent</th>
              <th>Commentaire</th>
            </tr>
          </thead>
          <tbody>
            {reglements.map((reglement) => (
              <tr key={reglement.id}>
                <td>{reglement.codeReglement}</td>
                <td>{formatDateTimeFr(reglement.dateReglement)}</td>
                <td>{reglement.typeReglementLibelle || formatTypeReglement(reglement.typeReglement)}</td>
                <td>{reglement.partenaireNom || "-"}</td>
                <td>{formatMoney(reglement.montant)}</td>
                <td>{reglement.modePaiementLibelle || formatModePaiement(reglement.modePaiement)}</td>
                <td>{reglement.referencePaiement || "-"}</td>
                <td>{reglement.agentPrenom} {reglement.agentNom}</td>
                <td>{reglement.commentaire || "-"}</td>
              </tr>
            ))}
            {reglements.length === 0 && (
              <tr><td colSpan="9">Aucun règlement trouvé</td></tr>
            )}
          </tbody>
        </table>
      </section>
    </section>
  );
}

function getTypeReglementForOperation(operation) {
  if (operation?.typeOperation === "DETTE") return "PAIEMENT_FOURNISSEUR";
  return "ENCAISSEMENT_CLIENT";
}

function isValidPositive(value) {
  return value !== "" && !Number.isNaN(Number(value)) && Number(value) > 0;
}

function normalizeOptionalText(value) {
  return value === null || value === undefined || value.trim() === "" ? null : value.trim();
}

function formatMoney(value) {
  if (value === null || value === undefined || value === "") return "-";
  return `${Number(value).toLocaleString("fr-FR")} F CFA`;
}

function formatDateFr(value) {
  if (!value) return "-";
  const text = String(value);
  if (/^\d{4}-\d{2}-\d{2}$/.test(text)) {
    const [year, month, day] = text.split("-");
    return `${day}-${month}-${year}`;
  }
  return text;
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

function formatTypeOperation(type) {
  if (type === "CREDIT") return "Crédit client";
  if (type === "DETTE") return "Dette fournisseur";
  return type || "-";
}

function formatTypeReglement(type) {
  if (type === "ENCAISSEMENT_CLIENT") return "Encaissement client";
  if (type === "PAIEMENT_FOURNISSEUR") return "Paiement fournisseur";
  return type || "-";
}

function formatModePaiement(mode) {
  if (mode === "ESPECES") return "Espèces";
  if (mode === "MOBILE_MONEY") return "Mobile Money";
  if (mode === "CHEQUE") return "Chèque";
  if (mode === "VIREMENT") return "Virement";
  return mode || "-";
}

function formatStatut(statut) {
  if (statut === "EN_COURS") return "En cours";
  if (statut === "PAYE") return "Payé";
  return statut || "-";
}
