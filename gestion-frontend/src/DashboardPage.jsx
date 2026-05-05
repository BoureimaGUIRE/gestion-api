import { useEffect, useState } from "react";
import { apiClient } from "./apiClient";

function formatDateTimeFr(value) {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  const day = String(date.getDate()).padStart(2, "0");
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const year = date.getFullYear();
  const hours = String(date.getHours()).padStart(2, "0");
  const minutes = String(date.getMinutes()).padStart(2, "0");
  return `${day}-${month}-${year} ${hours}:${minutes}`;
}

function formatMoney(value) {
  return `${Number(value || 0).toLocaleString("fr-FR", { maximumFractionDigits: 0 })} F CFA`;
}

function formatQuantity(value) {
  return Number(value || 0).toLocaleString("fr-FR", { maximumFractionDigits: 3 });
}

function formatStatus(statut) {
  const labels = {
    BROUILLON: "Brouillon",
    VALIDEE: "Validée",
    VALIDE: "Validé",
    ANNULEE: "Annulée",
    EN_COURS: "En cours",
    PAYE: "Payé"
  };
  return labels[statut] || statut || "-";
}

function formatTypeReglement(type) {
  const labels = {
    ENCAISSEMENT_CLIENT: "Encaissement client",
    PAIEMENT_FOURNISSEUR: "Paiement fournisseur"
  };
  return labels[type] || type || "-";
}

function formatModePaiement(mode) {
  const labels = {
    ESPECES: "Espèces",
    MOBILE_MONEY: "Mobile Money",
    CHEQUE: "Chèque",
    VIREMENT: "Virement",
    CREDIT: "Crédit"
  };
  return labels[mode] || mode || "-";
}

function formatMouvement(type) {
  const labels = {
    ENTREE: "Entrée",
    SORTIE: "Sortie",
    AJUSTEMENT: "Ajustement"
  };
  return labels[type] || type || "-";
}

export default function DashboardPage() {
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  useEffect(() => {
    loadDashboard();
  }, []);

  async function loadDashboard() {
    setLoading(true);
    setErrorMessage("");
    try {
      setDashboard(await apiClient.getDashboard());
    } catch (error) {
      console.error(error);
      setErrorMessage("Erreur lors du chargement du tableau de bord");
    } finally {
      setLoading(false);
    }
  }

  const kpis = dashboard?.kpis || {};

  return (
    <div className="dashboard-page">
      {errorMessage && <p className="error">{errorMessage}</p>}
      {loading && <p>Chargement du tableau de bord...</p>}

      <section className="dashboard-kpis">
        <KpiCard title="Chiffre d’affaires du jour" value={formatMoney(kpis.chiffreAffairesJour)} />
        <KpiCard title="Ventes du jour" value={kpis.nombreVentesJour || 0} />
        <KpiCard title="Encaissements du jour" value={formatMoney(kpis.encaissementsJour)} />
        <KpiCard title="Crédits clients en cours" value={formatMoney(kpis.creditsClientsEnCours)} />
        <KpiCard title="Dettes fournisseurs en cours" value={formatMoney(kpis.dettesFournisseursEnCours)} />
        <KpiCard title="Articles en alerte" value={kpis.nombreArticlesStockAlerte || 0} tone={(kpis.nombreArticlesStockAlerte || 0) > 0 ? "warning" : ""} />
        <KpiCard title="Transferts du jour" value={kpis.nombreTransfertsJour || 0} />
        <KpiCard title="Inventaires en cours" value={kpis.nombreInventairesEnCours || 0} />
      </section>

      <DashboardTable title="Alertes stock" emptyMessage="Aucune alerte stock">
        <thead>
          <tr>
            <th>Article</th>
            <th>Marque</th>
            <th>Catégorie</th>
            <th>Quantité</th>
            <th>Seuil</th>
            <th>Unité</th>
          </tr>
        </thead>
        <tbody>
          {dashboard?.alertesStock?.map((alerte) => (
            <tr key={alerte.articleId}>
              <td>{alerte.codeArticle} - {alerte.nomArticle}</td>
              <td>{alerte.marque || "-"}</td>
              <td>{alerte.categorie || "-"}</td>
              <td>{formatQuantity(alerte.quantite)}</td>
              <td>{formatQuantity(alerte.seuilAlerte)}</td>
              <td>{alerte.uniteStock || "-"}</td>
            </tr>
          ))}
          {!dashboard?.alertesStock?.length && <EmptyRow colSpan="6" message="Aucune alerte stock" />}
        </tbody>
      </DashboardTable>

      <div className="dashboard-sections-grid">
        <RecentSales rows={dashboard?.dernieresVentes || []} />
        <RecentPurchases rows={dashboard?.derniersAchats || []} />
        <RecentPayments rows={dashboard?.derniersReglements || []} />
        <RecentMovements rows={dashboard?.derniersMouvementsStock || []} />
      </div>
    </div>
  );
}

function KpiCard({ title, value, tone = "" }) {
  return (
    <article className={`kpi-card ${tone ? `kpi-${tone}` : ""}`}>
      <span>{title}</span>
      <strong>{value}</strong>
    </article>
  );
}

function DashboardTable({ title, children }) {
  return (
    <section className="dashboard-section">
      <h3>{title}</h3>
      <div className="table-wrapper">
        <table>{children}</table>
      </div>
    </section>
  );
}

function RecentSales({ rows }) {
  return (
    <DashboardTable title="Dernières ventes">
      <thead>
        <tr>
          <th>Date</th>
          <th>Référence</th>
          <th>Client</th>
          <th>Montant</th>
          <th>Payé</th>
          <th>Reste</th>
          <th>Statut</th>
        </tr>
      </thead>
      <tbody>
        {rows.map((row) => (
          <tr key={row.reference}>
            <td>{formatDateTimeFr(row.date)}</td>
            <td>{row.reference}</td>
            <td>{row.partenaireNom || "-"}</td>
            <td>{formatMoney(row.montantTotal)}</td>
            <td>{formatMoney(row.montantPaye)}</td>
            <td>{formatMoney(row.reste)}</td>
            <td><StatusBadge statut={row.statut} /></td>
          </tr>
        ))}
        {rows.length === 0 && <EmptyRow colSpan="7" message="Aucune vente récente" />}
      </tbody>
    </DashboardTable>
  );
}

function RecentPurchases({ rows }) {
  return (
    <DashboardTable title="Derniers achats">
      <thead>
        <tr>
          <th>Date</th>
          <th>Référence</th>
          <th>Fournisseur</th>
          <th>Montant</th>
          <th>Payé</th>
          <th>Reste</th>
          <th>Statut</th>
        </tr>
      </thead>
      <tbody>
        {rows.map((row) => (
          <tr key={row.reference}>
            <td>{formatDateTimeFr(row.date)}</td>
            <td>{row.reference}</td>
            <td>{row.partenaireNom || "-"}</td>
            <td>{formatMoney(row.montantTotal)}</td>
            <td>{formatMoney(row.montantPaye)}</td>
            <td>{formatMoney(row.reste)}</td>
            <td><StatusBadge statut={row.statut} /></td>
          </tr>
        ))}
        {rows.length === 0 && <EmptyRow colSpan="7" message="Aucun achat récent" />}
      </tbody>
    </DashboardTable>
  );
}

function RecentPayments({ rows }) {
  return (
    <DashboardTable title="Derniers règlements">
      <thead>
        <tr>
          <th>Date</th>
          <th>Code</th>
          <th>Type</th>
          <th>Partenaire</th>
          <th>Montant</th>
          <th>Mode</th>
        </tr>
      </thead>
      <tbody>
        {rows.map((row) => (
          <tr key={row.codeReglement}>
            <td>{formatDateTimeFr(row.date)}</td>
            <td>{row.codeReglement}</td>
            <td>{formatTypeReglement(row.typeReglement)}</td>
            <td>{row.partenaireNom || "-"}</td>
            <td>{formatMoney(row.montant)}</td>
            <td>{formatModePaiement(row.modePaiement)}</td>
          </tr>
        ))}
        {rows.length === 0 && <EmptyRow colSpan="6" message="Aucun règlement récent" />}
      </tbody>
    </DashboardTable>
  );
}

function RecentMovements({ rows }) {
  return (
    <DashboardTable title="Derniers mouvements de stock">
      <thead>
        <tr>
          <th>Date</th>
          <th>Article</th>
          <th>Mouvement</th>
          <th>Quantité</th>
          <th>Agent</th>
          <th>Référence</th>
        </tr>
      </thead>
      <tbody>
        {rows.map((row, index) => (
          <tr key={`${row.reference || "mouvement"}-${index}`}>
            <td>{formatDateTimeFr(row.date)}</td>
            <td>{row.article || "-"}</td>
            <td>{formatMouvement(row.typeMouvement)}</td>
            <td>{formatQuantity(row.quantite)}</td>
            <td>{row.agent || "-"}</td>
            <td>{row.reference || "-"}</td>
          </tr>
        ))}
        {rows.length === 0 && <EmptyRow colSpan="6" message="Aucun mouvement récent" />}
      </tbody>
    </DashboardTable>
  );
}

function StatusBadge({ statut }) {
  const danger = statut === "ANNULEE";
  const warning = statut === "BROUILLON" || statut === "EN_COURS";
  const className = danger ? "badge-danger" : warning ? "badge-warning" : "badge-success";
  return <span className={`badge ${className}`}>{formatStatus(statut)}</span>;
}

function EmptyRow({ colSpan, message }) {
  return (
    <tr>
      <td colSpan={colSpan}>{message}</td>
    </tr>
  );
}
