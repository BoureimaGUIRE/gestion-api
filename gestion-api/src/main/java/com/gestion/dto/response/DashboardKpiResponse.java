package com.gestion.dto.response;

import java.math.BigDecimal;

public class DashboardKpiResponse {

    private BigDecimal chiffreAffairesJour;
    private Long nombreVentesJour;
    private BigDecimal encaissementsJour;
    private BigDecimal creditsClientsEnCours;
    private BigDecimal dettesFournisseursEnCours;
    private Long nombreArticlesStockAlerte;
    private Long nombreTransfertsJour;
    private Long nombreInventairesEnCours;

    public BigDecimal getChiffreAffairesJour() { return chiffreAffairesJour; }
    public Long getNombreVentesJour() { return nombreVentesJour; }
    public BigDecimal getEncaissementsJour() { return encaissementsJour; }
    public BigDecimal getCreditsClientsEnCours() { return creditsClientsEnCours; }
    public BigDecimal getDettesFournisseursEnCours() { return dettesFournisseursEnCours; }
    public Long getNombreArticlesStockAlerte() { return nombreArticlesStockAlerte; }
    public Long getNombreTransfertsJour() { return nombreTransfertsJour; }
    public Long getNombreInventairesEnCours() { return nombreInventairesEnCours; }

    public void setChiffreAffairesJour(BigDecimal chiffreAffairesJour) { this.chiffreAffairesJour = chiffreAffairesJour; }
    public void setNombreVentesJour(Long nombreVentesJour) { this.nombreVentesJour = nombreVentesJour; }
    public void setEncaissementsJour(BigDecimal encaissementsJour) { this.encaissementsJour = encaissementsJour; }
    public void setCreditsClientsEnCours(BigDecimal creditsClientsEnCours) { this.creditsClientsEnCours = creditsClientsEnCours; }
    public void setDettesFournisseursEnCours(BigDecimal dettesFournisseursEnCours) { this.dettesFournisseursEnCours = dettesFournisseursEnCours; }
    public void setNombreArticlesStockAlerte(Long nombreArticlesStockAlerte) { this.nombreArticlesStockAlerte = nombreArticlesStockAlerte; }
    public void setNombreTransfertsJour(Long nombreTransfertsJour) { this.nombreTransfertsJour = nombreTransfertsJour; }
    public void setNombreInventairesEnCours(Long nombreInventairesEnCours) { this.nombreInventairesEnCours = nombreInventairesEnCours; }
}
