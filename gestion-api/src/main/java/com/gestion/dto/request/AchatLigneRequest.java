package com.gestion.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class AchatLigneRequest {
    @NotNull(message = "Article obligatoire")
    private Long articleId;
    @NotNull(message = "Quantité obligatoire")
    @DecimalMin(value = "0.001", message = "La quantité doit être supérieure à 0")
    private BigDecimal quantite;
    @NotNull(message = "Prix unitaire obligatoire")
    @DecimalMin(value = "0", message = "Le prix unitaire doit être positif ou égal à 0")
    private BigDecimal prixUnitaire;
    @DecimalMin(value = "0", message = "La remise ligne doit être positive ou égale à 0")
    private BigDecimal remiseLigne;
    @Size(max = 255, message = "Le commentaire ligne ne doit pas dépasser 255 caractères")
    private String commentaire;

    public Long getArticleId() { return articleId; }
    public BigDecimal getQuantite() { return quantite; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public BigDecimal getRemiseLigne() { return remiseLigne; }
    public String getCommentaire() { return commentaire; }
    public void setArticleId(Long articleId) { this.articleId = articleId; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }
    public void setPrixUnitaire(BigDecimal prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public void setRemiseLigne(BigDecimal remiseLigne) { this.remiseLigne = remiseLigne; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
