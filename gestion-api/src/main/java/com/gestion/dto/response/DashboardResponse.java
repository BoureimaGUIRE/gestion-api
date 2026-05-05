package com.gestion.dto.response;

import java.util.List;

public class DashboardResponse {

    private DashboardKpiResponse kpis;
    private List<DashboardStockAlertResponse> alertesStock;
    private List<DashboardOperationResponse> dernieresVentes;
    private List<DashboardOperationResponse> derniersAchats;
    private List<DashboardOperationResponse> derniersReglements;
    private List<DashboardOperationResponse> derniersMouvementsStock;

    public DashboardKpiResponse getKpis() { return kpis; }
    public List<DashboardStockAlertResponse> getAlertesStock() { return alertesStock; }
    public List<DashboardOperationResponse> getDernieresVentes() { return dernieresVentes; }
    public List<DashboardOperationResponse> getDerniersAchats() { return derniersAchats; }
    public List<DashboardOperationResponse> getDerniersReglements() { return derniersReglements; }
    public List<DashboardOperationResponse> getDerniersMouvementsStock() { return derniersMouvementsStock; }

    public void setKpis(DashboardKpiResponse kpis) { this.kpis = kpis; }
    public void setAlertesStock(List<DashboardStockAlertResponse> alertesStock) { this.alertesStock = alertesStock; }
    public void setDernieresVentes(List<DashboardOperationResponse> dernieresVentes) { this.dernieresVentes = dernieresVentes; }
    public void setDerniersAchats(List<DashboardOperationResponse> derniersAchats) { this.derniersAchats = derniersAchats; }
    public void setDerniersReglements(List<DashboardOperationResponse> derniersReglements) { this.derniersReglements = derniersReglements; }
    public void setDerniersMouvementsStock(List<DashboardOperationResponse> derniersMouvementsStock) { this.derniersMouvementsStock = derniersMouvementsStock; }
}
