package com.gestion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DashboardOperationResponse {

    private LocalDateTime date;
    private String reference;
    private String codeReglement;
    private String partenaireNom;
    private BigDecimal montantTotal;
    private BigDecimal montantPaye;
    private BigDecimal reste;
    private BigDecimal montant;
    private String statut;
    private String typeReglement;
    private String modePaiement;
    private String article;
    private String typeMouvement;
    private BigDecimal quantite;
    private String agent;
    private String commentaire;

    public LocalDateTime getDate() { return date; }
    public String getReference() { return reference; }
    public String getCodeReglement() { return codeReglement; }
    public String getPartenaireNom() { return partenaireNom; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public BigDecimal getMontantPaye() { return montantPaye; }
    public BigDecimal getReste() { return reste; }
    public BigDecimal getMontant() { return montant; }
    public String getStatut() { return statut; }
    public String getTypeReglement() { return typeReglement; }
    public String getModePaiement() { return modePaiement; }
    public String getArticle() { return article; }
    public String getTypeMouvement() { return typeMouvement; }
    public BigDecimal getQuantite() { return quantite; }
    public String getAgent() { return agent; }
    public String getCommentaire() { return commentaire; }

    public void setDate(LocalDateTime date) { this.date = date; }
    public void setReference(String reference) { this.reference = reference; }
    public void setCodeReglement(String codeReglement) { this.codeReglement = codeReglement; }
    public void setPartenaireNom(String partenaireNom) { this.partenaireNom = partenaireNom; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }
    public void setMontantPaye(BigDecimal montantPaye) { this.montantPaye = montantPaye; }
    public void setReste(BigDecimal reste) { this.reste = reste; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setTypeReglement(String typeReglement) { this.typeReglement = typeReglement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public void setArticle(String article) { this.article = article; }
    public void setTypeMouvement(String typeMouvement) { this.typeMouvement = typeMouvement; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }
    public void setAgent(String agent) { this.agent = agent; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
