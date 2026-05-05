package com.gestion.dto.response;

import java.math.BigDecimal;

public class StockReportResponse {

    private Long stockId;
    private Long articleId;
    private String codeArticle;
    private String nomArticle;
    private String articleNomAffichage;
    private String marque;
    private String categorie;
    private String codeBarre;
    private String uniteStock;
    private BigDecimal quantiteParUnite;
    private String uniteDetail;
    private BigDecimal quantite;
    private BigDecimal seuilAlerte;
    private String statutStock;
    private BigDecimal prixAchatCourant;
    private BigDecimal prixVenteCourant;
    private BigDecimal valeurStockAchat;
    private BigDecimal valeurStockVente;

    public Long getStockId() { return stockId; }
    public Long getArticleId() { return articleId; }
    public String getCodeArticle() { return codeArticle; }
    public String getNomArticle() { return nomArticle; }
    public String getArticleNomAffichage() { return articleNomAffichage; }
    public String getMarque() { return marque; }
    public String getCategorie() { return categorie; }
    public String getCodeBarre() { return codeBarre; }
    public String getUniteStock() { return uniteStock; }
    public BigDecimal getQuantiteParUnite() { return quantiteParUnite; }
    public String getUniteDetail() { return uniteDetail; }
    public BigDecimal getQuantite() { return quantite; }
    public BigDecimal getSeuilAlerte() { return seuilAlerte; }
    public String getStatutStock() { return statutStock; }
    public BigDecimal getPrixAchatCourant() { return prixAchatCourant; }
    public BigDecimal getPrixVenteCourant() { return prixVenteCourant; }
    public BigDecimal getValeurStockAchat() { return valeurStockAchat; }
    public BigDecimal getValeurStockVente() { return valeurStockVente; }

    public void setStockId(Long stockId) { this.stockId = stockId; }
    public void setArticleId(Long articleId) { this.articleId = articleId; }
    public void setCodeArticle(String codeArticle) { this.codeArticle = codeArticle; }
    public void setNomArticle(String nomArticle) { this.nomArticle = nomArticle; }
    public void setArticleNomAffichage(String articleNomAffichage) { this.articleNomAffichage = articleNomAffichage; }
    public void setMarque(String marque) { this.marque = marque; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public void setCodeBarre(String codeBarre) { this.codeBarre = codeBarre; }
    public void setUniteStock(String uniteStock) { this.uniteStock = uniteStock; }
    public void setQuantiteParUnite(BigDecimal quantiteParUnite) { this.quantiteParUnite = quantiteParUnite; }
    public void setUniteDetail(String uniteDetail) { this.uniteDetail = uniteDetail; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }
    public void setSeuilAlerte(BigDecimal seuilAlerte) { this.seuilAlerte = seuilAlerte; }
    public void setStatutStock(String statutStock) { this.statutStock = statutStock; }
    public void setPrixAchatCourant(BigDecimal prixAchatCourant) { this.prixAchatCourant = prixAchatCourant; }
    public void setPrixVenteCourant(BigDecimal prixVenteCourant) { this.prixVenteCourant = prixVenteCourant; }
    public void setValeurStockAchat(BigDecimal valeurStockAchat) { this.valeurStockAchat = valeurStockAchat; }
    public void setValeurStockVente(BigDecimal valeurStockVente) { this.valeurStockVente = valeurStockVente; }
}
