package com.gestion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "prix_article")
public class PrixArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "succursale_id", nullable = false)
    private Succursale succursale;

    @Column(name = "prix_achat", nullable = false)
    private BigDecimal prixAchat;

    @Column(name = "prix_vente", nullable = false)
    private BigDecimal prixVente;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by")
    private Agent createdBy;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "updated_by")
    private Agent updatedBy;

    @Column(name = "cloture_at")
    private LocalDateTime clotureAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cloture_by")
    private Agent clotureBy;

    @Column(name = "motif_cloture")
    private String motifCloture;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public Long getId() { return id; }
    public Article getArticle() { return article; }
    public Succursale getSuccursale() { return succursale; }
    public BigDecimal getPrixAchat() { return prixAchat; }
    public BigDecimal getPrixVente() { return prixVente; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public Boolean getActif() { return actif; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public Agent getCreatedBy() { return createdBy; }
    public Agent getUpdatedBy() { return updatedBy; }
    public LocalDateTime getClotureAt() { return clotureAt; }
    public Agent getClotureBy() { return clotureBy; }
    public String getMotifCloture() { return motifCloture; }
    public Long getVersion() { return version; }

    public void setId(Long id) { this.id = id; }
    public void setArticle(Article article) { this.article = article; }
    public void setSuccursale(Succursale succursale) { this.succursale = succursale; }
    public void setPrixAchat(BigDecimal prixAchat) { this.prixAchat = prixAchat; }
    public void setPrixVente(BigDecimal prixVente) { this.prixVente = prixVente; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public void setActif(Boolean actif) { this.actif = actif; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setCreatedBy(Agent createdBy) { this.createdBy = createdBy; }
    public void setUpdatedBy(Agent updatedBy) { this.updatedBy = updatedBy; }
    public void setClotureAt(LocalDateTime clotureAt) { this.clotureAt = clotureAt; }
    public void setClotureBy(Agent clotureBy) { this.clotureBy = clotureBy; }
    public void setMotifCloture(String motifCloture) { this.motifCloture = motifCloture; }
    public void setVersion(Long version) { this.version = version; }
}
