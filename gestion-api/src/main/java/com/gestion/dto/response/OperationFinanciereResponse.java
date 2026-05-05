package com.gestion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OperationFinanciereResponse {
    private Long id;
    private String reference;
    private String typeOperation;
    private String typeOperationLibelle;
    private BigDecimal montant;
    private BigDecimal solde;
    private LocalDate dateOperation;
    private LocalDate dateEcheance;
    private String statut;
    private String statutLibelle;
    private Long partenaireId;
    private String partenaireCode;
    private String partenaireNom;
    private Long succursaleId;
    private String succursaleNom;

    public Long getId() { return id; }
    public String getReference() { return reference; }
    public String getTypeOperation() { return typeOperation; }
    public String getTypeOperationLibelle() { return typeOperationLibelle; }
    public BigDecimal getMontant() { return montant; }
    public BigDecimal getSolde() { return solde; }
    public LocalDate getDateOperation() { return dateOperation; }
    public LocalDate getDateEcheance() { return dateEcheance; }
    public String getStatut() { return statut; }
    public String getStatutLibelle() { return statutLibelle; }
    public Long getPartenaireId() { return partenaireId; }
    public String getPartenaireCode() { return partenaireCode; }
    public String getPartenaireNom() { return partenaireNom; }
    public Long getSuccursaleId() { return succursaleId; }
    public String getSuccursaleNom() { return succursaleNom; }
    public void setId(Long id) { this.id = id; }
    public void setReference(String reference) { this.reference = reference; }
    public void setTypeOperation(String typeOperation) { this.typeOperation = typeOperation; }
    public void setTypeOperationLibelle(String typeOperationLibelle) { this.typeOperationLibelle = typeOperationLibelle; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public void setSolde(BigDecimal solde) { this.solde = solde; }
    public void setDateOperation(LocalDate dateOperation) { this.dateOperation = dateOperation; }
    public void setDateEcheance(LocalDate dateEcheance) { this.dateEcheance = dateEcheance; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setStatutLibelle(String statutLibelle) { this.statutLibelle = statutLibelle; }
    public void setPartenaireId(Long partenaireId) { this.partenaireId = partenaireId; }
    public void setPartenaireCode(String partenaireCode) { this.partenaireCode = partenaireCode; }
    public void setPartenaireNom(String partenaireNom) { this.partenaireNom = partenaireNom; }
    public void setSuccursaleId(Long succursaleId) { this.succursaleId = succursaleId; }
    public void setSuccursaleNom(String succursaleNom) { this.succursaleNom = succursaleNom; }
}
