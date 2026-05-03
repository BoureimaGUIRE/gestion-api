package com.gestion.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class InventaireCreateRequest {
    @NotNull
    private LocalDate dateInventaire;
    private String commentaire;

    public LocalDate getDateInventaire() { return dateInventaire; }
    public String getCommentaire() { return commentaire; }
    public void setDateInventaire(LocalDate dateInventaire) { this.dateInventaire = dateInventaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
