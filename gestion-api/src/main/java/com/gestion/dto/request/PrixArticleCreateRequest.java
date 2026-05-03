package com.gestion.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PrixArticleCreateRequest {

    @NotNull
    private Long articleId;

    @NotNull
    @DecimalMin(value = "0.0")
    private BigDecimal prixAchat;

    @NotNull
    @DecimalMin(value = "0.0")
    private BigDecimal prixVente;

    @NotNull
    private LocalDate dateDebut;

    public Long getArticleId() { return articleId; }
    public BigDecimal getPrixAchat() { return prixAchat; }
    public BigDecimal getPrixVente() { return prixVente; }
    public LocalDate getDateDebut() { return dateDebut; }

    public void setArticleId(Long articleId) { this.articleId = articleId; }
    public void setPrixAchat(BigDecimal prixAchat) { this.prixAchat = prixAchat; }
    public void setPrixVente(BigDecimal prixVente) { this.prixVente = prixVente; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
}
