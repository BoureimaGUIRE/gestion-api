package com.gestion.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "article")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_article", nullable = false, unique = true, length = 100)
    private String codeArticle;

    @Column(name = "code_barre", unique = true, length = 100)
    private String codeBarre;

    @Column(name = "nom", nullable = false, length = 200)
    private String nom;

    @Column(name = "marque", length = 100)
    private String marque;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "unite_stock_id")
    private UniteMesure uniteStock;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "unite_detail_id")
    private UniteMesure uniteDetail;

    @Column(name = "quantite_par_unite")
    private BigDecimal quantiteParUnite;

    @OneToOne(mappedBy = "article", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private DimensionArticle dimensionArticle;

    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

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

    public Categorie getCategorie() {
        return categorie;
    }

    public UniteMesure getUniteStock() {
        return uniteStock;
    }

    public UniteMesure getUniteDetail() {
        return uniteDetail;
    }

    public BigDecimal getQuantiteParUnite() {
        return quantiteParUnite;
    }

    public DimensionArticle getDimensionArticle() {
        return dimensionArticle;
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

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public void setUniteStock(UniteMesure uniteStock) {
        this.uniteStock = uniteStock;
    }

    public void setUniteDetail(UniteMesure uniteDetail) {
        this.uniteDetail = uniteDetail;
    }

    public void setQuantiteParUnite(BigDecimal quantiteParUnite) {
        this.quantiteParUnite = quantiteParUnite;
    }

    public void setDimensionArticle(DimensionArticle dimensionArticle) {
        if (dimensionArticle != null) {
            dimensionArticle.setArticle(this);
        }

        this.dimensionArticle = dimensionArticle;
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
}
