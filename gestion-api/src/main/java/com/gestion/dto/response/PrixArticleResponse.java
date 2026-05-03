package com.gestion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class PrixArticleResponse {

    private Long id;
    private Long articleId;
    private String articleCode;
    private String articleNom;
    private String articleNomAffichage;
    private String articleMarque;
    private String categorieLibelle;
    private Long succursaleId;
    private String succursaleCode;
    private String succursaleNom;
    private BigDecimal prixAchat;
    private BigDecimal prixVente;
    private BigDecimal marge;
    private BigDecimal tauxMarge;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Boolean actif;
    private String statut;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdByNom;
    private String updatedByNom;
    private LocalDateTime clotureAt;
    private String clotureByNom;
    private String motifCloture;
    private Long version;

    public Long getId() { return id; }
    public Long getArticleId() { return articleId; }
    public String getArticleCode() { return articleCode; }
    public String getArticleNom() { return articleNom; }
    public String getArticleNomAffichage() { return articleNomAffichage; }
    public String getArticleMarque() { return articleMarque; }
    public String getCategorieLibelle() { return categorieLibelle; }
    public Long getSuccursaleId() { return succursaleId; }
    public String getSuccursaleCode() { return succursaleCode; }
    public String getSuccursaleNom() { return succursaleNom; }
    public BigDecimal getPrixAchat() { return prixAchat; }
    public BigDecimal getPrixVente() { return prixVente; }
    public BigDecimal getMarge() { return marge; }
    public BigDecimal getTauxMarge() { return tauxMarge; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public Boolean getActif() { return actif; }
    public String getStatut() { return statut; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getCreatedByNom() { return createdByNom; }
    public String getUpdatedByNom() { return updatedByNom; }
    public LocalDateTime getClotureAt() { return clotureAt; }
    public String getClotureByNom() { return clotureByNom; }
    public String getMotifCloture() { return motifCloture; }
    public Long getVersion() { return version; }

    public void setId(Long id) { this.id = id; }
    public void setArticleId(Long articleId) { this.articleId = articleId; }
    public void setArticleCode(String articleCode) { this.articleCode = articleCode; }
    public void setArticleNom(String articleNom) { this.articleNom = articleNom; }
    public void setArticleNomAffichage(String articleNomAffichage) { this.articleNomAffichage = articleNomAffichage; }
    public void setArticleMarque(String articleMarque) { this.articleMarque = articleMarque; }
    public void setCategorieLibelle(String categorieLibelle) { this.categorieLibelle = categorieLibelle; }
    public void setSuccursaleId(Long succursaleId) { this.succursaleId = succursaleId; }
    public void setSuccursaleCode(String succursaleCode) { this.succursaleCode = succursaleCode; }
    public void setSuccursaleNom(String succursaleNom) { this.succursaleNom = succursaleNom; }
    public void setPrixAchat(BigDecimal prixAchat) { this.prixAchat = prixAchat; }
    public void setPrixVente(BigDecimal prixVente) { this.prixVente = prixVente; }
    public void setMarge(BigDecimal marge) { this.marge = marge; }
    public void setTauxMarge(BigDecimal tauxMarge) { this.tauxMarge = tauxMarge; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public void setActif(Boolean actif) { this.actif = actif; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setCreatedByNom(String createdByNom) { this.createdByNom = createdByNom; }
    public void setUpdatedByNom(String updatedByNom) { this.updatedByNom = updatedByNom; }
    public void setClotureAt(LocalDateTime clotureAt) { this.clotureAt = clotureAt; }
    public void setClotureByNom(String clotureByNom) { this.clotureByNom = clotureByNom; }
    public void setMotifCloture(String motifCloture) { this.motifCloture = motifCloture; }
    public void setVersion(Long version) { this.version = version; }
}
