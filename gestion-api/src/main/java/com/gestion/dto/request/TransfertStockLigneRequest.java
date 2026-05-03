package com.gestion.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class TransfertStockLigneRequest {

    @NotNull(message = "Article obligatoire")
    private Long articleId;

    @NotNull(message = "Quantité obligatoire")
    @DecimalMin(value = "0.001", message = "La quantité doit être supérieure à 0")
    private BigDecimal quantite;

    @Size(max = 255, message = "Le commentaire ligne ne doit pas dépasser 255 caractères")
    private String commentaire;

    public Long getArticleId() {
        return articleId;
    }

    public BigDecimal getQuantite() {
        return quantite;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public void setQuantite(BigDecimal quantite) {
        this.quantite = quantite;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
