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

@Entity
@Table(name = "inventaire_ligne")
public class InventaireLigne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "inventaire_id", nullable = false)
    private Inventaire inventaire;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;

    @Column(name = "quantite_theorique", nullable = false)
    private BigDecimal quantiteTheorique;

    @Column(name = "quantite_physique")
    private BigDecimal quantitePhysique;

    @Column(name = "ecart")
    private BigDecimal ecart;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public Long getId() { return id; }
    public Inventaire getInventaire() { return inventaire; }
    public Stock getStock() { return stock; }
    public BigDecimal getQuantiteTheorique() { return quantiteTheorique; }
    public BigDecimal getQuantitePhysique() { return quantitePhysique; }
    public BigDecimal getEcart() { return ecart; }
    public Long getVersion() { return version; }

    public void setId(Long id) { this.id = id; }
    public void setInventaire(Inventaire inventaire) { this.inventaire = inventaire; }
    public void setStock(Stock stock) { this.stock = stock; }
    public void setQuantiteTheorique(BigDecimal quantiteTheorique) { this.quantiteTheorique = quantiteTheorique; }
    public void setQuantitePhysique(BigDecimal quantitePhysique) { this.quantitePhysique = quantitePhysique; }
    public void setEcart(BigDecimal ecart) { this.ecart = ecart; }
    public void setVersion(Long version) { this.version = version; }
}
