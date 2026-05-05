package com.gestion.dto.request;

import jakarta.validation.constraints.Size;

public class VenteCancelRequest {
    @Size(max = 255, message = "Le commentaire ne doit pas dépasser 255 caractères")
    private String commentaire;

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
