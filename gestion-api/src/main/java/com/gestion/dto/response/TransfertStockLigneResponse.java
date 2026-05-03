package com.gestion.dto.response;

import java.math.BigDecimal;

public class TransfertStockLigneResponse {

    private Long id;
    private Long articleId;
    private String articleCode;
    private String articleNom;
    private String articleNomAffichage;
    private String articleMarque;
    private String categorieLibelle;
    private String uniteStockLibelle;
    private BigDecimal quantite;
    private String commentaire;

    public Long getId() {
        return id;
    }

    public Long getArticleId() {
        return articleId;
    }

    public String getArticleCode() {
        return articleCode;
    }

    public String getArticleNom() {
        return articleNom;
    }

    public String getArticleNomAffichage() {
        return articleNomAffichage;
    }

    public String getArticleMarque() {
        return articleMarque;
    }

    public String getCategorieLibelle() {
        return categorieLibelle;
    }

    public String getUniteStockLibelle() {
        return uniteStockLibelle;
    }

    public BigDecimal getQuantite() {
        return quantite;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public void setArticleCode(String articleCode) {
        this.articleCode = articleCode;
    }

    public void setArticleNom(String articleNom) {
        this.articleNom = articleNom;
    }

    public void setArticleNomAffichage(String articleNomAffichage) {
        this.articleNomAffichage = articleNomAffichage;
    }

    public void setArticleMarque(String articleMarque) {
        this.articleMarque = articleMarque;
    }

    public void setCategorieLibelle(String categorieLibelle) {
        this.categorieLibelle = categorieLibelle;
    }

    public void setUniteStockLibelle(String uniteStockLibelle) {
        this.uniteStockLibelle = uniteStockLibelle;
    }

    public void setQuantite(BigDecimal quantite) {
        this.quantite = quantite;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
