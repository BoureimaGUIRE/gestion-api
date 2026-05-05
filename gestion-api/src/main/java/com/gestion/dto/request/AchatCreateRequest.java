package com.gestion.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public class AchatCreateRequest {
    @NotNull(message = "Fournisseur obligatoire")
    private Long fournisseurId;
    private String modePaiement;
    @DecimalMin(value = "0", message = "Le montant payé doit être positif ou égal à 0")
    private BigDecimal montantPaye;
    @DecimalMin(value = "0", message = "La remise doit être positive ou égale à 0")
    private BigDecimal remise;
    @Size(max = 255, message = "Le commentaire ne doit pas dépasser 255 caractères")
    private String commentaire;
    @Valid
    @NotEmpty(message = "Veuillez ajouter au moins un article")
    private List<AchatLigneRequest> lignes;
    @Size(max = 100, message = "La référence paiement ne doit pas dépasser 100 caractères")
    private String referencePaiement;
    @Size(max = 255, message = "Le commentaire paiement ne doit pas dépasser 255 caractères")
    private String commentairePaiement;

    public Long getFournisseurId() { return fournisseurId; }
    public String getModePaiement() { return modePaiement; }
    public BigDecimal getMontantPaye() { return montantPaye; }
    public BigDecimal getRemise() { return remise; }
    public String getCommentaire() { return commentaire; }
    public List<AchatLigneRequest> getLignes() { return lignes; }
    public String getReferencePaiement() { return referencePaiement; }
    public String getCommentairePaiement() { return commentairePaiement; }
    public void setFournisseurId(Long fournisseurId) { this.fournisseurId = fournisseurId; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public void setMontantPaye(BigDecimal montantPaye) { this.montantPaye = montantPaye; }
    public void setRemise(BigDecimal remise) { this.remise = remise; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    public void setLignes(List<AchatLigneRequest> lignes) { this.lignes = lignes; }
    public void setReferencePaiement(String referencePaiement) { this.referencePaiement = referencePaiement; }
    public void setCommentairePaiement(String commentairePaiement) { this.commentairePaiement = commentairePaiement; }
}
