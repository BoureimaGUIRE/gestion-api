package com.gestion.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class StockInitRequest {

    @NotNull
    private Long articleId;

    @NotNull
    @DecimalMin(value = "0.0")
    private BigDecimal quantite;

    @NotNull
    @DecimalMin(value = "0.0")
    private BigDecimal seuilAlerte;

    private String commentaire;

    public Long getArticleId() {
        return articleId;
    }

    public BigDecimal getQuantite() {
        return quantite;
    }

    public BigDecimal getSeuilAlerte() {
        return seuilAlerte;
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

    public void setSeuilAlerte(BigDecimal seuilAlerte) {
        this.seuilAlerte = seuilAlerte;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
