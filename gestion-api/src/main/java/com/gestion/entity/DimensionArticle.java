package com.gestion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "dimension_article")
public class DimensionArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false, unique = true)
    private Article article;

    @Column(name = "poids")
    private BigDecimal poids;

    @Column(name = "unite_poids", length = 20)
    private String unitePoids;

    @Column(name = "longueur")
    private BigDecimal longueur;

    @Column(name = "largeur")
    private BigDecimal largeur;

    @Column(name = "hauteur")
    private BigDecimal hauteur;

    @Column(name = "epaisseur")
    private BigDecimal epaisseur;

    @Column(name = "unite_dimension", length = 20)
    private String uniteDimension;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public Long getId() {
        return id;
    }

    public Article getArticle() {
        return article;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setArticle(Article article) {
        this.article = article;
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

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
