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

import java.math.BigDecimal;

@Entity
@Table(name = "inventaire_correction_ligne")
public class InventaireCorrectionLigne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "correction_id", nullable = false)
    private InventaireCorrection correction;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "inventaire_ligne_id", nullable = false)
    private InventaireLigne inventaireLigne;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;

    @Column(name = "quantite_physique_avant", nullable = false)
    private BigDecimal quantitePhysiqueAvant;

    @Column(name = "quantite_physique_apres", nullable = false)
    private BigDecimal quantitePhysiqueApres;

    @Column(name = "ecart_avant", nullable = false)
    private BigDecimal ecartAvant;

    @Column(name = "ecart_apres", nullable = false)
    private BigDecimal ecartApres;

    @Column(name = "commentaire")
    private String commentaire;

    public Long getId() { return id; }
    public InventaireCorrection getCorrection() { return correction; }
    public InventaireLigne getInventaireLigne() { return inventaireLigne; }
    public Stock getStock() { return stock; }
    public BigDecimal getQuantitePhysiqueAvant() { return quantitePhysiqueAvant; }
    public BigDecimal getQuantitePhysiqueApres() { return quantitePhysiqueApres; }
    public BigDecimal getEcartAvant() { return ecartAvant; }
    public BigDecimal getEcartApres() { return ecartApres; }
    public String getCommentaire() { return commentaire; }

    public void setId(Long id) { this.id = id; }
    public void setCorrection(InventaireCorrection correction) { this.correction = correction; }
    public void setInventaireLigne(InventaireLigne inventaireLigne) { this.inventaireLigne = inventaireLigne; }
    public void setStock(Stock stock) { this.stock = stock; }
    public void setQuantitePhysiqueAvant(BigDecimal quantitePhysiqueAvant) { this.quantitePhysiqueAvant = quantitePhysiqueAvant; }
    public void setQuantitePhysiqueApres(BigDecimal quantitePhysiqueApres) { this.quantitePhysiqueApres = quantitePhysiqueApres; }
    public void setEcartAvant(BigDecimal ecartAvant) { this.ecartAvant = ecartAvant; }
    public void setEcartApres(BigDecimal ecartApres) { this.ecartApres = ecartApres; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
