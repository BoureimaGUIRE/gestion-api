package com.gestion.dto.response;

import java.math.BigDecimal;

public class InventaireCorrectionLigneResponse {
    private Long id;
    private Long correctionId;
    private Long inventaireLigneId;
    private Long stockId;
    private String articleCode;
    private String articleNomAffichage;
    private String marque;
    private String categorieLibelle;
    private String uniteStockLibelle;
    private BigDecimal quantiteTheorique;
    private BigDecimal quantitePhysiqueAvant;
    private BigDecimal quantitePhysiqueApres;
    private BigDecimal ecartAvant;
    private BigDecimal ecartApres;
    private String commentaire;

    public Long getId() { return id; }
    public Long getCorrectionId() { return correctionId; }
    public Long getInventaireLigneId() { return inventaireLigneId; }
    public Long getStockId() { return stockId; }
    public String getArticleCode() { return articleCode; }
    public String getArticleNomAffichage() { return articleNomAffichage; }
    public String getMarque() { return marque; }
    public String getCategorieLibelle() { return categorieLibelle; }
    public String getUniteStockLibelle() { return uniteStockLibelle; }
    public BigDecimal getQuantiteTheorique() { return quantiteTheorique; }
    public BigDecimal getQuantitePhysiqueAvant() { return quantitePhysiqueAvant; }
    public BigDecimal getQuantitePhysiqueApres() { return quantitePhysiqueApres; }
    public BigDecimal getEcartAvant() { return ecartAvant; }
    public BigDecimal getEcartApres() { return ecartApres; }
    public String getCommentaire() { return commentaire; }

    public void setId(Long id) { this.id = id; }
    public void setCorrectionId(Long correctionId) { this.correctionId = correctionId; }
    public void setInventaireLigneId(Long inventaireLigneId) { this.inventaireLigneId = inventaireLigneId; }
    public void setStockId(Long stockId) { this.stockId = stockId; }
    public void setArticleCode(String articleCode) { this.articleCode = articleCode; }
    public void setArticleNomAffichage(String articleNomAffichage) { this.articleNomAffichage = articleNomAffichage; }
    public void setMarque(String marque) { this.marque = marque; }
    public void setCategorieLibelle(String categorieLibelle) { this.categorieLibelle = categorieLibelle; }
    public void setUniteStockLibelle(String uniteStockLibelle) { this.uniteStockLibelle = uniteStockLibelle; }
    public void setQuantiteTheorique(BigDecimal quantiteTheorique) { this.quantiteTheorique = quantiteTheorique; }
    public void setQuantitePhysiqueAvant(BigDecimal quantitePhysiqueAvant) { this.quantitePhysiqueAvant = quantitePhysiqueAvant; }
    public void setQuantitePhysiqueApres(BigDecimal quantitePhysiqueApres) { this.quantitePhysiqueApres = quantitePhysiqueApres; }
    public void setEcartAvant(BigDecimal ecartAvant) { this.ecartAvant = ecartAvant; }
    public void setEcartApres(BigDecimal ecartApres) { this.ecartApres = ecartApres; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
