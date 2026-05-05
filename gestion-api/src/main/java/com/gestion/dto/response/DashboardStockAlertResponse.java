package com.gestion.dto.response;

import java.math.BigDecimal;

public class DashboardStockAlertResponse {

    private Long articleId;
    private String codeArticle;
    private String nomArticle;
    private String marque;
    private String categorie;
    private BigDecimal quantite;
    private BigDecimal seuilAlerte;
    private String uniteStock;

    public Long getArticleId() { return articleId; }
    public String getCodeArticle() { return codeArticle; }
    public String getNomArticle() { return nomArticle; }
    public String getMarque() { return marque; }
    public String getCategorie() { return categorie; }
    public BigDecimal getQuantite() { return quantite; }
    public BigDecimal getSeuilAlerte() { return seuilAlerte; }
    public String getUniteStock() { return uniteStock; }

    public void setArticleId(Long articleId) { this.articleId = articleId; }
    public void setCodeArticle(String codeArticle) { this.codeArticle = codeArticle; }
    public void setNomArticle(String nomArticle) { this.nomArticle = nomArticle; }
    public void setMarque(String marque) { this.marque = marque; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }
    public void setSeuilAlerte(BigDecimal seuilAlerte) { this.seuilAlerte = seuilAlerte; }
    public void setUniteStock(String uniteStock) { this.uniteStock = uniteStock; }
}
