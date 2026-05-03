package com.gestion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MouvementStockResponse {

    private Long id;
    private LocalDateTime dateMouvement;
    private String article;
    private String typeMouvement;
    private BigDecimal quantite;
    private BigDecimal signeEcart;
    private String agent;
    private String reference;
    private String commentaire;

    public Long getId() { return id; }
    public LocalDateTime getDateMouvement() { return dateMouvement; }
    public String getArticle() { return article; }
    public String getTypeMouvement() { return typeMouvement; }
    public BigDecimal getQuantite() { return quantite; }
    public BigDecimal getSigneEcart() { return signeEcart; }
    public String getAgent() { return agent; }
    public String getReference() { return reference; }
    public String getCommentaire() { return commentaire; }

    public void setId(Long id) { this.id = id; }
    public void setDateMouvement(LocalDateTime dateMouvement) { this.dateMouvement = dateMouvement; }
    public void setArticle(String article) { this.article = article; }
    public void setTypeMouvement(String typeMouvement) { this.typeMouvement = typeMouvement; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }
    public void setSigneEcart(BigDecimal signeEcart) { this.signeEcart = signeEcart; }
    public void setAgent(String agent) { this.agent = agent; }
    public void setReference(String reference) { this.reference = reference; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
