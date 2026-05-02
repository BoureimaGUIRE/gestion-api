package com.gestion.dto.response;

import java.time.LocalDateTime;
import java.math.BigDecimal;

public class ArticleResponse {

    private Long id;
    private String codeArticle;
    private String codeBarre;
    private String nom;
    private String nomAffichage;
    private String marque;
    private Boolean actif;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long version;
    private Integer categorieId;
    private String categorieCode;
    private String categorieLibelle;
    private Integer uniteStockId;
    private String uniteStockCode;
    private String uniteStockLibelle;
    private Integer uniteDetailId;
    private String uniteDetailCode;
    private String uniteDetailLibelle;
    private BigDecimal quantiteParUnite;
    private BigDecimal poids;
    private String unitePoids;
    private BigDecimal longueur;
    private BigDecimal largeur;
    private BigDecimal hauteur;
    private BigDecimal epaisseur;
    private String uniteDimension;

    public Long getId() {
        return id;
    }

    public String getCodeArticle() {
        return codeArticle;
    }

    public String getCodeBarre() {
        return codeBarre;
    }

    public String getNom() {
        return nom;
    }

    public String getNomAffichage() {
        return nomAffichage;
    }

    public String getMarque() {
        return marque;
    }

    public Boolean getActif() {
        return actif;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }

    public Integer getCategorieId() {
        return categorieId;
    }

    public String getCategorieCode() {
        return categorieCode;
    }

    public String getCategorieLibelle() {
        return categorieLibelle;
    }

    public Integer getUniteStockId() {
        return uniteStockId;
    }

    public String getUniteStockCode() {
        return uniteStockCode;
    }

    public String getUniteStockLibelle() {
        return uniteStockLibelle;
    }

    public Integer getUniteDetailId() {
        return uniteDetailId;
    }

    public String getUniteDetailCode() {
        return uniteDetailCode;
    }

    public String getUniteDetailLibelle() {
        return uniteDetailLibelle;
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

    public void setId(Long id) {
        this.id = id;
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

    public void setNomAffichage(String nomAffichage) {
        this.nomAffichage = nomAffichage;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public void setCategorieId(Integer categorieId) {
        this.categorieId = categorieId;
    }

    public void setCategorieCode(String categorieCode) {
        this.categorieCode = categorieCode;
    }

    public void setCategorieLibelle(String categorieLibelle) {
        this.categorieLibelle = categorieLibelle;
    }

    public void setUniteStockId(Integer uniteStockId) {
        this.uniteStockId = uniteStockId;
    }

    public void setUniteStockCode(String uniteStockCode) {
        this.uniteStockCode = uniteStockCode;
    }

    public void setUniteStockLibelle(String uniteStockLibelle) {
        this.uniteStockLibelle = uniteStockLibelle;
    }

    public void setUniteDetailId(Integer uniteDetailId) {
        this.uniteDetailId = uniteDetailId;
    }

    public void setUniteDetailCode(String uniteDetailCode) {
        this.uniteDetailCode = uniteDetailCode;
    }

    public void setUniteDetailLibelle(String uniteDetailLibelle) {
        this.uniteDetailLibelle = uniteDetailLibelle;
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

}
