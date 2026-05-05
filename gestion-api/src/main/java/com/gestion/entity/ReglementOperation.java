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
@Table(name = "reglement_operation")
public class ReglementOperation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_reglement", nullable = false, unique = true, updatable = false, length = 100)
    private String codeReglement;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "operation_financiere_id", nullable = false)
    private OperationFinanciere operationFinanciere;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "succursale_id", nullable = false)
    private Succursale succursale;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "partenaire_id")
    private Partenaire partenaire;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(name = "type_reglement", nullable = false, length = 40)
    private String typeReglement;

    @Column(name = "mode_paiement", nullable = false, length = 30)
    private String modePaiement;

    @Column(name = "montant", nullable = false)
    private BigDecimal montant;

    @Column(name = "reference_paiement", length = 100)
    private String referencePaiement;

    @Column(name = "date_reglement", nullable = false)
    private LocalDateTime dateReglement;

    @Column(name = "commentaire")
    private String commentaire;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public String getCodeReglement() { return codeReglement; }
    public OperationFinanciere getOperationFinanciere() { return operationFinanciere; }
    public Succursale getSuccursale() { return succursale; }
    public Partenaire getPartenaire() { return partenaire; }
    public Agent getAgent() { return agent; }
    public String getTypeReglement() { return typeReglement; }
    public String getModePaiement() { return modePaiement; }
    public BigDecimal getMontant() { return montant; }
    public String getReferencePaiement() { return referencePaiement; }
    public LocalDateTime getDateReglement() { return dateReglement; }
    public String getCommentaire() { return commentaire; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setId(Long id) { this.id = id; }
    public void setCodeReglement(String codeReglement) { this.codeReglement = codeReglement; }
    public void setOperationFinanciere(OperationFinanciere operationFinanciere) { this.operationFinanciere = operationFinanciere; }
    public void setSuccursale(Succursale succursale) { this.succursale = succursale; }
    public void setPartenaire(Partenaire partenaire) { this.partenaire = partenaire; }
    public void setAgent(Agent agent) { this.agent = agent; }
    public void setTypeReglement(String typeReglement) { this.typeReglement = typeReglement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public void setReferencePaiement(String referencePaiement) { this.referencePaiement = referencePaiement; }
    public void setDateReglement(LocalDateTime dateReglement) { this.dateReglement = dateReglement; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
