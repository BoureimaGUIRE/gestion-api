package com.gestion.dto.response;

import java.math.BigDecimal;

public class VenteArticleDisponibleResponse {
    private Long articleId;
    private String articleCode;
    private String articleNom;
    private String articleNomAffichage;
    private String marque;
    private String categorieLibelle;
    private String uniteStockLibelle;
    private BigDecimal quantiteParUnite;
    private String uniteDetailLibelle;
    private BigDecimal stockDisponible;
    private BigDecimal prixVente;

    public Long getArticleId() { return articleId; }
    public String getArticleCode() { return articleCode; }
    public String getArticleNom() { return articleNom; }
    public String getArticleNomAffichage() { return articleNomAffichage; }
    public String getMarque() { return marque; }
    public String getCategorieLibelle() { return categorieLibelle; }
    public String getUniteStockLibelle() { return uniteStockLibelle; }
    public BigDecimal getQuantiteParUnite() { return quantiteParUnite; }
    public String getUniteDetailLibelle() { return uniteDetailLibelle; }
    public BigDecimal getStockDisponible() { return stockDisponible; }
    public BigDecimal getPrixVente() { return prixVente; }
    public void setArticleId(Long articleId) { this.articleId = articleId; }
    public void setArticleCode(String articleCode) { this.articleCode = articleCode; }
    public void setArticleNom(String articleNom) { this.articleNom = articleNom; }
    public void setArticleNomAffichage(String articleNomAffichage) { this.articleNomAffichage = articleNomAffichage; }
    public void setMarque(String marque) { this.marque = marque; }
    public void setCategorieLibelle(String categorieLibelle) { this.categorieLibelle = categorieLibelle; }
    public void setUniteStockLibelle(String uniteStockLibelle) { this.uniteStockLibelle = uniteStockLibelle; }
    public void setQuantiteParUnite(BigDecimal quantiteParUnite) { this.quantiteParUnite = quantiteParUnite; }
    public void setUniteDetailLibelle(String uniteDetailLibelle) { this.uniteDetailLibelle = uniteDetailLibelle; }
    public void setStockDisponible(BigDecimal stockDisponible) { this.stockDisponible = stockDisponible; }
    public void setPrixVente(BigDecimal prixVente) { this.prixVente = prixVente; }
}
