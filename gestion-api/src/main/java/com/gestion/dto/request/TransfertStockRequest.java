package com.gestion.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class TransfertStockRequest {

    @NotNull(message = "Succursale destination obligatoire")
    private Long succursaleDestinationId;

    @Size(max = 255, message = "Le commentaire ne doit pas dépasser 255 caractères")
    private String commentaire;

    @Valid
    @NotEmpty(message = "Au moins une ligne de transfert est obligatoire")
    private List<TransfertStockLigneRequest> lignes;

    public Long getSuccursaleDestinationId() {
        return succursaleDestinationId;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public List<TransfertStockLigneRequest> getLignes() {
        return lignes;
    }

    public void setSuccursaleDestinationId(Long succursaleDestinationId) {
        this.succursaleDestinationId = succursaleDestinationId;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public void setLignes(List<TransfertStockLigneRequest> lignes) {
        this.lignes = lignes;
    }
}
