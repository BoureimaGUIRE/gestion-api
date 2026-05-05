package com.gestion.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ReglementCreateRequest {

    @NotNull(message = "Opération financière obligatoire")
    private Long operationFinanciereId;

    @NotBlank(message = "Type règlement obligatoire")
    private String typeReglement;

    @NotBlank(message = "Mode paiement obligatoire")
    private String modePaiement;

    @NotNull(message = "Montant obligatoire")
    @DecimalMin(value = "0.01", message = "Le montant du règlement doit être supérieur à zéro")
    private BigDecimal montant;

    @Size(max = 100, message = "La référence paiement ne doit pas dépasser 100 caractères")
    private String referencePaiement;

    @Size(max = 255, message = "Le commentaire ne doit pas dépasser 255 caractères")
    private String commentaire;

    public Long getOperationFinanciereId() { return operationFinanciereId; }
    public String getTypeReglement() { return typeReglement; }
    public String getModePaiement() { return modePaiement; }
    public BigDecimal getMontant() { return montant; }
    public String getReferencePaiement() { return referencePaiement; }
    public String getCommentaire() { return commentaire; }
    public void setOperationFinanciereId(Long operationFinanciereId) { this.operationFinanciereId = operationFinanciereId; }
    public void setTypeReglement(String typeReglement) { this.typeReglement = typeReglement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public void setReferencePaiement(String referencePaiement) { this.referencePaiement = referencePaiement; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
