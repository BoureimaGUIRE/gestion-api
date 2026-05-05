package com.gestion.dto.response;

import java.math.BigDecimal;

public class VenteLigneResponse {
    private Long id;
    private Long articleId;
    private String articleCode;
    private String articleNom;
    private String articleNomAffichage;
    private String marque;
    private String categorieLibelle;
    private String uniteStockLibelle;
    private BigDecimal quantiteParUnite;
    private String uniteDetailLibelle;
    private BigDecimal quantite;
    private BigDecimal prixUnitaire;
    private BigDecimal remiseLigne;
    private BigDecimal montantLigne;
    private BigDecimal stockDisponible;
    private String commentaire;

    public Long getId() { return id; }
    public Long getArticleId() { return articleId; }
    public String getArticleCode() { return articleCode; }
    public String getArticleNom() { return articleNom; }
    public String getArticleNomAffichage() { return articleNomAffichage; }
    public String getMarque() { return marque; }
    public String getCategorieLibelle() { return categorieLibelle; }
    public String getUniteStockLibelle() { return uniteStockLibelle; }
    public BigDecimal getQuantiteParUnite() { return quantiteParUnite; }
    public String getUniteDetailLibelle() { return uniteDetailLibelle; }
    public BigDecimal getQuantite() { return quantite; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public BigDecimal getRemiseLigne() { return remiseLigne; }
    public BigDecimal getMontantLigne() { return montantLigne; }
    public BigDecimal getStockDisponible() { return stockDisponible; }
    public String getCommentaire() { return commentaire; }
    public void setId(Long id) { this.id = id; }
    public void setArticleId(Long articleId) { this.articleId = articleId; }
    public void setArticleCode(String articleCode) { this.articleCode = articleCode; }
    public void setArticleNom(String articleNom) { this.articleNom = articleNom; }
    public void setArticleNomAffichage(String articleNomAffichage) { this.articleNomAffichage = articleNomAffichage; }
    public void setMarque(String marque) { this.marque = marque; }
    public void setCategorieLibelle(String categorieLibelle) { this.categorieLibelle = categorieLibelle; }
    public void setUniteStockLibelle(String uniteStockLibelle) { this.uniteStockLibelle = uniteStockLibelle; }
    public void setQuantiteParUnite(BigDecimal quantiteParUnite) { this.quantiteParUnite = quantiteParUnite; }
    public void setUniteDetailLibelle(String uniteDetailLibelle) { this.uniteDetailLibelle = uniteDetailLibelle; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }
    public void setPrixUnitaire(BigDecimal prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public void setRemiseLigne(BigDecimal remiseLigne) { this.remiseLigne = remiseLigne; }
    public void setMontantLigne(BigDecimal montantLigne) { this.montantLigne = montantLigne; }
    public void setStockDisponible(BigDecimal stockDisponible) { this.stockDisponible = stockDisponible; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
