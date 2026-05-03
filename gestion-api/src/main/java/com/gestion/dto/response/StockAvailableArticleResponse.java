package com.gestion.dto.response;

import java.math.BigDecimal;

public class StockAvailableArticleResponse {

    private Long id;
    private String codeArticle;
    private String nom;
    private String nomAffichage;
    private String marque;
    private String categorieLibelle;
    private String codeBarre;
    private String uniteStockLibelle;
    private BigDecimal quantiteParUnite;
    private String uniteDetailLibelle;

    public Long getId() { return id; }
    public String getCodeArticle() { return codeArticle; }
    public String getNom() { return nom; }
    public String getNomAffichage() { return nomAffichage; }
    public String getMarque() { return marque; }
    public String getCategorieLibelle() { return categorieLibelle; }
    public String getCodeBarre() { return codeBarre; }
    public String getUniteStockLibelle() { return uniteStockLibelle; }
    public BigDecimal getQuantiteParUnite() { return quantiteParUnite; }
    public String getUniteDetailLibelle() { return uniteDetailLibelle; }

    public void setId(Long id) { this.id = id; }
    public void setCodeArticle(String codeArticle) { this.codeArticle = codeArticle; }
    public void setNom(String nom) { this.nom = nom; }
    public void setNomAffichage(String nomAffichage) { this.nomAffichage = nomAffichage; }
    public void setMarque(String marque) { this.marque = marque; }
    public void setCategorieLibelle(String categorieLibelle) { this.categorieLibelle = categorieLibelle; }
    public void setCodeBarre(String codeBarre) { this.codeBarre = codeBarre; }
    public void setUniteStockLibelle(String uniteStockLibelle) { this.uniteStockLibelle = uniteStockLibelle; }
    public void setQuantiteParUnite(BigDecimal quantiteParUnite) { this.quantiteParUnite = quantiteParUnite; }
    public void setUniteDetailLibelle(String uniteDetailLibelle) { this.uniteDetailLibelle = uniteDetailLibelle; }
}
