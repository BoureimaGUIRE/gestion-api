package com.gestion.dto.request;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public class StockUpdateRequest {

    @DecimalMin(value = "0.0")
    private BigDecimal quantite;

    @DecimalMin(value = "0.0")
    private BigDecimal seuilAlerte;

    private String commentaire;

    public BigDecimal getQuantite() {
        return quantite;
    }

    public BigDecimal getSeuilAlerte() {
        return seuilAlerte;
    }

    public String getCommentaire() {
        return commentaire;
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
