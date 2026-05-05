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
import java.time.LocalDate;

@Entity
@Table(name = "operation_financiere")
public class OperationFinanciere {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "succursale_id", nullable = false)
    private Succursale succursale;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "partenaire_id")
    private Partenaire partenaire;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(name = "type_operation", nullable = false, length = 30)
    private String typeOperation;

    @Column(name = "montant", nullable = false)
    private BigDecimal montant;

    @Column(name = "solde", nullable = false)
    private BigDecimal solde;

    @Column(name = "date_operation", nullable = false)
    private LocalDate dateOperation;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Column(name = "statut", nullable = false, length = 30)
    private String statut;

    @Column(name = "reference", length = 100)
    private String reference;

    public Long getId() { return id; }
    public Succursale getSuccursale() { return succursale; }
    public Partenaire getPartenaire() { return partenaire; }
    public Agent getAgent() { return agent; }
    public String getTypeOperation() { return typeOperation; }
    public BigDecimal getMontant() { return montant; }
    public BigDecimal getSolde() { return solde; }
    public LocalDate getDateOperation() { return dateOperation; }
    public LocalDate getDateEcheance() { return dateEcheance; }
    public String getStatut() { return statut; }
    public String getReference() { return reference; }

    public void setId(Long id) { this.id = id; }
    public void setSuccursale(Succursale succursale) { this.succursale = succursale; }
    public void setPartenaire(Partenaire partenaire) { this.partenaire = partenaire; }
    public void setAgent(Agent agent) { this.agent = agent; }
    public void setTypeOperation(String typeOperation) { this.typeOperation = typeOperation; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public void setSolde(BigDecimal solde) { this.solde = solde; }
    public void setDateOperation(LocalDate dateOperation) { this.dateOperation = dateOperation; }
    public void setDateEcheance(LocalDate dateEcheance) { this.dateEcheance = dateEcheance; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setReference(String reference) { this.reference = reference; }
}
