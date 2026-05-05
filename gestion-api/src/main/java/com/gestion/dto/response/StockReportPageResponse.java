package com.gestion.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class StockReportPageResponse {

    private Long totalArticles;
    private BigDecimal totalQuantite;
    private BigDecimal totalValeurAchat;
    private BigDecimal totalValeurVente;
    private Long totalAlertes;
    private Long totalRuptures;
    private List<StockReportResponse> lignes;

    public Long getTotalArticles() { return totalArticles; }
    public BigDecimal getTotalQuantite() { return totalQuantite; }
    public BigDecimal getTotalValeurAchat() { return totalValeurAchat; }
    public BigDecimal getTotalValeurVente() { return totalValeurVente; }
    public Long getTotalAlertes() { return totalAlertes; }
    public Long getTotalRuptures() { return totalRuptures; }
    public List<StockReportResponse> getLignes() { return lignes; }

    public void setTotalArticles(Long totalArticles) { this.totalArticles = totalArticles; }
    public void setTotalQuantite(BigDecimal totalQuantite) { this.totalQuantite = totalQuantite; }
    public void setTotalValeurAchat(BigDecimal totalValeurAchat) { this.totalValeurAchat = totalValeurAchat; }
    public void setTotalValeurVente(BigDecimal totalValeurVente) { this.totalValeurVente = totalValeurVente; }
    public void setTotalAlertes(Long totalAlertes) { this.totalAlertes = totalAlertes; }
    public void setTotalRuptures(Long totalRuptures) { this.totalRuptures = totalRuptures; }
    public void setLignes(List<StockReportResponse> lignes) { this.lignes = lignes; }
}
