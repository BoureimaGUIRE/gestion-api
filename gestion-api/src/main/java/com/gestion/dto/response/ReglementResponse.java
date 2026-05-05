package com.gestion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReglementResponse {
    private Long id;
    private String codeReglement;
    private Long operationFinanciereId;
    private String referenceOperation;
    private String typeReglement;
    private String typeReglementLibelle;
    private String modePaiement;
    private String modePaiementLibelle;
    private BigDecimal montant;
    private String referencePaiement;
    private LocalDateTime dateReglement;
    private Long partenaireId;
    private String partenaireCode;
    private String partenaireNom;
    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private Long succursaleId;
    private String succursaleNom;
    private String commentaire;

    public Long getId() { return id; }
    public String getCodeReglement() { return codeReglement; }
    public Long getOperationFinanciereId() { return operationFinanciereId; }
    public String getReferenceOperation() { return referenceOperation; }
    public String getTypeReglement() { return typeReglement; }
    public String getTypeReglementLibelle() { return typeReglementLibelle; }
    public String getModePaiement() { return modePaiement; }
    public String getModePaiementLibelle() { return modePaiementLibelle; }
    public BigDecimal getMontant() { return montant; }
    public String getReferencePaiement() { return referencePaiement; }
    public LocalDateTime getDateReglement() { return dateReglement; }
    public Long getPartenaireId() { return partenaireId; }
    public String getPartenaireCode() { return partenaireCode; }
    public String getPartenaireNom() { return partenaireNom; }
    public Long getAgentId() { return agentId; }
    public String getAgentNom() { return agentNom; }
    public String getAgentPrenom() { return agentPrenom; }
    public Long getSuccursaleId() { return succursaleId; }
    public String getSuccursaleNom() { return succursaleNom; }
    public String getCommentaire() { return commentaire; }
    public void setId(Long id) { this.id = id; }
    public void setCodeReglement(String codeReglement) { this.codeReglement = codeReglement; }
    public void setOperationFinanciereId(Long operationFinanciereId) { this.operationFinanciereId = operationFinanciereId; }
    public void setReferenceOperation(String referenceOperation) { this.referenceOperation = referenceOperation; }
    public void setTypeReglement(String typeReglement) { this.typeReglement = typeReglement; }
    public void setTypeReglementLibelle(String typeReglementLibelle) { this.typeReglementLibelle = typeReglementLibelle; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public void setModePaiementLibelle(String modePaiementLibelle) { this.modePaiementLibelle = modePaiementLibelle; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public void setReferencePaiement(String referencePaiement) { this.referencePaiement = referencePaiement; }
    public void setDateReglement(LocalDateTime dateReglement) { this.dateReglement = dateReglement; }
    public void setPartenaireId(Long partenaireId) { this.partenaireId = partenaireId; }
    public void setPartenaireCode(String partenaireCode) { this.partenaireCode = partenaireCode; }
    public void setPartenaireNom(String partenaireNom) { this.partenaireNom = partenaireNom; }
    public void setAgentId(Long agentId) { this.agentId = agentId; }
    public void setAgentNom(String agentNom) { this.agentNom = agentNom; }
    public void setAgentPrenom(String agentPrenom) { this.agentPrenom = agentPrenom; }
    public void setSuccursaleId(Long succursaleId) { this.succursaleId = succursaleId; }
    public void setSuccursaleNom(String succursaleNom) { this.succursaleNom = succursaleNom; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
