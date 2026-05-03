package com.gestion.dto.response;

import java.math.BigDecimal;

public class InventaireLigneResponse {
    private Long id;
    private Long inventaireId;
    private Long stockId;
    private Long articleId;
    private String articleCode;
    private String articleNom;
    private String articleNomAffichage;
    private String marque;
    private String categorieLibelle;
    private String uniteStockLibelle;
    private BigDecimal quantiteParUnite;
    private String uniteDetailLibelle;
    private BigDecimal quantiteTheorique;
    private BigDecimal quantitePhysique;
    private BigDecimal ecart;
    private Long version;

    public Long getId() { return id; }
    public Long getInventaireId() { return inventaireId; }
    public Long getStockId() { return stockId; }
    public Long getArticleId() { return articleId; }
    public String getArticleCode() { return articleCode; }
    public String getArticleNom() { return articleNom; }
    public String getArticleNomAffichage() { return articleNomAffichage; }
    public String getMarque() { return marque; }
    public String getCategorieLibelle() { return categorieLibelle; }
    public String getUniteStockLibelle() { return uniteStockLibelle; }
    public BigDecimal getQuantiteParUnite() { return quantiteParUnite; }
    public String getUniteDetailLibelle() { return uniteDetailLibelle; }
    public BigDecimal getQuantiteTheorique() { return quantiteTheorique; }
    public BigDecimal getQuantitePhysique() { return quantitePhysique; }
    public BigDecimal getEcart() { return ecart; }
    public Long getVersion() { return version; }

    public void setId(Long id) { this.id = id; }
    public void setInventaireId(Long inventaireId) { this.inventaireId = inventaireId; }
    public void setStockId(Long stockId) { this.stockId = stockId; }
    public void setArticleId(Long articleId) { this.articleId = articleId; }
    public void setArticleCode(String articleCode) { this.articleCode = articleCode; }
    public void setArticleNom(String articleNom) { this.articleNom = articleNom; }
    public void setArticleNomAffichage(String articleNomAffichage) { this.articleNomAffichage = articleNomAffichage; }
    public void setMarque(String marque) { this.marque = marque; }
    public void setCategorieLibelle(String categorieLibelle) { this.categorieLibelle = categorieLibelle; }
    public void setUniteStockLibelle(String uniteStockLibelle) { this.uniteStockLibelle = uniteStockLibelle; }
    public void setQuantiteParUnite(BigDecimal quantiteParUnite) { this.quantiteParUnite = quantiteParUnite; }
    public void setUniteDetailLibelle(String uniteDetailLibelle) { this.uniteDetailLibelle = uniteDetailLibelle; }
    public void setQuantiteTheorique(BigDecimal quantiteTheorique) { this.quantiteTheorique = quantiteTheorique; }
    public void setQuantitePhysique(BigDecimal quantitePhysique) { this.quantitePhysique = quantitePhysique; }
    public void setEcart(BigDecimal ecart) { this.ecart = ecart; }
    public void setVersion(Long version) { this.version = version; }
}
