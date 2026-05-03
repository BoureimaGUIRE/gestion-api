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
import java.time.LocalDateTime;

@Entity
@Table(name = "mouvement_stock")
public class MouvementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @Column(name = "type_mouvement", nullable = false, length = 50)
    private String typeMouvement;

    @Column(name = "quantite", nullable = false)
    private BigDecimal quantite;

    @Column(name = "signe_ecart")
    private BigDecimal signeEcart;

    @Column(name = "date_mouvement", nullable = false)
    private LocalDateTime dateMouvement;

    @Column(name = "reference", length = 100)
    private String reference;

    @Column(name = "commentaire")
    private String commentaire;

    @Column(name = "transfert_id")
    private Long transfertId;

    @Column(name = "inventaire_id")
    private Long inventaireId;

    @Column(name = "correction_id")
    private Long correctionId;

    public Long getId() {
        return id;
    }

    public Stock getStock() {
        return stock;
    }

    public Agent getAgent() {
        return agent;
    }

    public String getTypeMouvement() {
        return typeMouvement;
    }

    public BigDecimal getQuantite() {
        return quantite;
    }

    public BigDecimal getSigneEcart() {
        return signeEcart;
    }

    public LocalDateTime getDateMouvement() {
        return dateMouvement;
    }

    public String getReference() {
        return reference;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public Long getTransfertId() {
        return transfertId;
    }

    public Long getInventaireId() {
        return inventaireId;
    }

    public Long getCorrectionId() {
        return correctionId;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setStock(Stock stock) {
        this.stock = stock;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }

    public void setTypeMouvement(String typeMouvement) {
        this.typeMouvement = typeMouvement;
    }

    public void setQuantite(BigDecimal quantite) {
        this.quantite = quantite;
    }

    public void setSigneEcart(BigDecimal signeEcart) {
        this.signeEcart = signeEcart;
    }

    public void setDateMouvement(LocalDateTime dateMouvement) {
        this.dateMouvement = dateMouvement;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public void setTransfertId(Long transfertId) {
        this.transfertId = transfertId;
    }

    public void setInventaireId(Long inventaireId) {
        this.inventaireId = inventaireId;
    }

    public void setCorrectionId(Long correctionId) {
        this.correctionId = correctionId;
    }
}
