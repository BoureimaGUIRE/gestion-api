package com.gestion.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class VenteValidateRequest {
    private String modePaiement;
    @DecimalMin(value = "0", message = "Le montant payé doit être positif ou égal à 0")
    private BigDecimal montantPaye;
    @Size(max = 100, message = "La référence paiement ne doit pas dépasser 100 caractères")
    private String referencePaiement;
    @Size(max = 255, message = "Le commentaire paiement ne doit pas dépasser 255 caractères")
    private String commentairePaiement;

    public String getModePaiement() { return modePaiement; }
    public BigDecimal getMontantPaye() { return montantPaye; }
    public String getReferencePaiement() { return referencePaiement; }
    public String getCommentairePaiement() { return commentairePaiement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public void setMontantPaye(BigDecimal montantPaye) { this.montantPaye = montantPaye; }
    public void setReferencePaiement(String referencePaiement) { this.referencePaiement = referencePaiement; }
    public void setCommentairePaiement(String commentairePaiement) { this.commentairePaiement = commentairePaiement; }
}
