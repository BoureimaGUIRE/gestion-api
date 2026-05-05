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
import java.time.LocalDateTime;

@Entity
@Table(name = "achat")
public class Achat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_achat", nullable = false, unique = true, updatable = false, length = 100)
    private String codeAchat;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "succursale_id", nullable = false)
    private Succursale succursale;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fournisseur_id", nullable = false)
    private Partenaire fournisseur;

    @Column(name = "date_achat", nullable = false)
    private LocalDateTime dateAchat;

    @Column(name = "statut", nullable = false, length = 20)
    private String statut;

    @Column(name = "mode_paiement", length = 30)
    private String modePaiement;

    @Column(name = "montant_total", nullable = false)
    private BigDecimal montantTotal;

    @Column(name = "montant_paye", nullable = false)
    private BigDecimal montantPaye;

    @Column(name = "montant_restant", nullable = false)
    private BigDecimal montantRestant;

    @Column(name = "remise", nullable = false)
    private BigDecimal remise;

    @Column(name = "commentaire")
    private String commentaire;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "validated_by")
    private Agent validatedBy;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public Long getId() { return id; }
    public String getCodeAchat() { return codeAchat; }
    public Succursale getSuccursale() { return succursale; }
    public Agent getAgent() { return agent; }
    public Partenaire getFournisseur() { return fournisseur; }
    public LocalDateTime getDateAchat() { return dateAchat; }
    public String getStatut() { return statut; }
    public String getModePaiement() { return modePaiement; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public BigDecimal getMontantPaye() { return montantPaye; }
    public BigDecimal getMontantRestant() { return montantRestant; }
    public BigDecimal getRemise() { return remise; }
    public String getCommentaire() { return commentaire; }
    public LocalDateTime getValidatedAt() { return validatedAt; }
    public Agent getValidatedBy() { return validatedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }

    public void setId(Long id) { this.id = id; }
    public void setCodeAchat(String codeAchat) { this.codeAchat = codeAchat; }
    public void setSuccursale(Succursale succursale) { this.succursale = succursale; }
    public void setAgent(Agent agent) { this.agent = agent; }
    public void setFournisseur(Partenaire fournisseur) { this.fournisseur = fournisseur; }
    public void setDateAchat(LocalDateTime dateAchat) { this.dateAchat = dateAchat; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }
    public void setMontantPaye(BigDecimal montantPaye) { this.montantPaye = montantPaye; }
    public void setMontantRestant(BigDecimal montantRestant) { this.montantRestant = montantRestant; }
    public void setRemise(BigDecimal remise) { this.remise = remise; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    public void setValidatedAt(LocalDateTime validatedAt) { this.validatedAt = validatedAt; }
    public void setValidatedBy(Agent validatedBy) { this.validatedBy = validatedBy; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setVersion(Long version) { this.version = version; }
}
