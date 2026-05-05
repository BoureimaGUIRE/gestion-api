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
@Table(name = "paiement_vente")
public class PaiementVente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vente_id", nullable = false)
    private Vente vente;

    @Column(name = "mode_paiement", nullable = false, length = 30)
    private String modePaiement;

    @Column(name = "montant", nullable = false)
    private BigDecimal montant;

    @Column(name = "reference_paiement", length = 100)
    private String referencePaiement;

    @Column(name = "date_paiement", nullable = false)
    private LocalDateTime datePaiement;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(name = "commentaire")
    private String commentaire;

    public Long getId() { return id; }
    public Vente getVente() { return vente; }
    public String getModePaiement() { return modePaiement; }
    public BigDecimal getMontant() { return montant; }
    public String getReferencePaiement() { return referencePaiement; }
    public LocalDateTime getDatePaiement() { return datePaiement; }
    public Agent getAgent() { return agent; }
    public String getCommentaire() { return commentaire; }

    public void setId(Long id) { this.id = id; }
    public void setVente(Vente vente) { this.vente = vente; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public void setReferencePaiement(String referencePaiement) { this.referencePaiement = referencePaiement; }
    public void setDatePaiement(LocalDateTime datePaiement) { this.datePaiement = datePaiement; }
    public void setAgent(Agent agent) { this.agent = agent; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
