package com.gestion.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public class ArticleUpdateRequest {

    @NotBlank(message = "Le code article est obligatoire")
    private String codeArticle;

    private String codeBarre;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    private String marque;

    private Integer categorieId;
    private Integer uniteStockId;
    private Integer uniteDetailId;
    private BigDecimal quantiteParUnite;
    private BigDecimal poids;
    private String unitePoids;
    private BigDecimal longueur;
    private BigDecimal largeur;
    private BigDecimal hauteur;
    private BigDecimal epaisseur;
    private String uniteDimension;
    private Boolean actif;

    public String getCodeArticle() {
        return codeArticle;
    }

    public String getCodeBarre() {
        return codeBarre;
    }

    public String getNom() {
        return nom;
    }

    public String getMarque() {
        return marque;
    }

    public Integer getCategorieId() {
        return categorieId;
    }

    public Integer getUniteStockId() {
        return uniteStockId;
    }

    public Integer getUniteDetailId() {
        return uniteDetailId;
    }

    public BigDecimal getQuantiteParUnite() {
        return quantiteParUnite;
    }

    public BigDecimal getPoids() {
        return poids;
    }

    public String getUnitePoids() {
        return unitePoids;
    }

    public BigDecimal getLongueur() {
        return longueur;
    }

    public BigDecimal getLargeur() {
        return largeur;
    }

    public BigDecimal getHauteur() {
        return hauteur;
    }

    public BigDecimal getEpaisseur() {
        return epaisseur;
    }

    public String getUniteDimension() {
        return uniteDimension;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setCodeArticle(String codeArticle) {
        this.codeArticle = codeArticle;
    }

    public void setCodeBarre(String codeBarre) {
        this.codeBarre = codeBarre;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public void setCategorieId(Integer categorieId) {
        this.categorieId = categorieId;
    }

    public void setUniteStockId(Integer uniteStockId) {
        this.uniteStockId = uniteStockId;
    }

    public void setUniteDetailId(Integer uniteDetailId) {
        this.uniteDetailId = uniteDetailId;
    }

    public void setQuantiteParUnite(BigDecimal quantiteParUnite) {
        this.quantiteParUnite = quantiteParUnite;
    }

    public void setPoids(BigDecimal poids) {
        this.poids = poids;
    }

    public void setUnitePoids(String unitePoids) {
        this.unitePoids = unitePoids;
    }

    public void setLongueur(BigDecimal longueur) {
        this.longueur = longueur;
    }

    public void setLargeur(BigDecimal largeur) {
        this.largeur = largeur;
    }

    public void setHauteur(BigDecimal hauteur) {
        this.hauteur = hauteur;
    }

    public void setEpaisseur(BigDecimal epaisseur) {
        this.epaisseur = epaisseur;
    }

    public void setUniteDimension(String uniteDimension) {
        this.uniteDimension = uniteDimension;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }
}
