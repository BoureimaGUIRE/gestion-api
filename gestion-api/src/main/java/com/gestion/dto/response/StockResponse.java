package com.gestion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StockResponse {

    private Long id;
    private Long articleId;
    private String articleCode;
    private String articleCodeBarre;
    private String articleNom;
    private String articleNomAffichage;
    private String articleMarque;
    private String categorieLibelle;
    private String uniteStockLibelle;
    private String uniteDetailLibelle;
    private BigDecimal quantiteParUnite;
    private Long succursaleId;
    private String succursaleCode;
    private String succursaleNom;
    private BigDecimal quantite;
    private BigDecimal seuilAlerte;
    private Boolean alerteStock;
    private LocalDateTime updatedAt;
    private Long version;

    public Long getId() { return id; }
    public Long getArticleId() { return articleId; }
    public String getArticleCode() { return articleCode; }
    public String getArticleCodeBarre() { return articleCodeBarre; }
    public String getArticleNom() { return articleNom; }
    public String getArticleNomAffichage() { return articleNomAffichage; }
    public String getArticleMarque() { return articleMarque; }
    public String getCategorieLibelle() { return categorieLibelle; }
    public String getUniteStockLibelle() { return uniteStockLibelle; }
    public String getUniteDetailLibelle() { return uniteDetailLibelle; }
    public BigDecimal getQuantiteParUnite() { return quantiteParUnite; }
    public Long getSuccursaleId() { return succursaleId; }
    public String getSuccursaleCode() { return succursaleCode; }
    public String getSuccursaleNom() { return succursaleNom; }
    public BigDecimal getQuantite() { return quantite; }
    public BigDecimal getSeuilAlerte() { return seuilAlerte; }
    public Boolean getAlerteStock() { return alerteStock; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }

    public void setId(Long id) { this.id = id; }
    public void setArticleId(Long articleId) { this.articleId = articleId; }
    public void setArticleCode(String articleCode) { this.articleCode = articleCode; }
    public void setArticleCodeBarre(String articleCodeBarre) { this.articleCodeBarre = articleCodeBarre; }
    public void setArticleNom(String articleNom) { this.articleNom = articleNom; }
    public void setArticleNomAffichage(String articleNomAffichage) { this.articleNomAffichage = articleNomAffichage; }
    public void setArticleMarque(String articleMarque) { this.articleMarque = articleMarque; }
    public void setCategorieLibelle(String categorieLibelle) { this.categorieLibelle = categorieLibelle; }
    public void setUniteStockLibelle(String uniteStockLibelle) { this.uniteStockLibelle = uniteStockLibelle; }
    public void setUniteDetailLibelle(String uniteDetailLibelle) { this.uniteDetailLibelle = uniteDetailLibelle; }
    public void setQuantiteParUnite(BigDecimal quantiteParUnite) { this.quantiteParUnite = quantiteParUnite; }
    public void setSuccursaleId(Long succursaleId) { this.succursaleId = succursaleId; }
    public void setSuccursaleCode(String succursaleCode) { this.succursaleCode = succursaleCode; }
    public void setSuccursaleNom(String succursaleNom) { this.succursaleNom = succursaleNom; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }
    public void setSeuilAlerte(BigDecimal seuilAlerte) { this.seuilAlerte = seuilAlerte; }
    public void setAlerteStock(Boolean alerteStock) { this.alerteStock = alerteStock; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setVersion(Long version) { this.version = version; }
}
