package com.gestion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaiementVenteResponse {
    private Long id;
    private String modePaiement;
    private String modePaiementLibelle;
    private BigDecimal montant;
    private String referencePaiement;
    private LocalDateTime datePaiement;
    private String agentNom;
    private String commentaire;

    public Long getId() { return id; }
    public String getModePaiement() { return modePaiement; }
    public String getModePaiementLibelle() { return modePaiementLibelle; }
    public BigDecimal getMontant() { return montant; }
    public String getReferencePaiement() { return referencePaiement; }
    public LocalDateTime getDatePaiement() { return datePaiement; }
    public String getAgentNom() { return agentNom; }
    public String getCommentaire() { return commentaire; }
    public void setId(Long id) { this.id = id; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public void setModePaiementLibelle(String modePaiementLibelle) { this.modePaiementLibelle = modePaiementLibelle; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public void setReferencePaiement(String referencePaiement) { this.referencePaiement = referencePaiement; }
    public void setDatePaiement(LocalDateTime datePaiement) { this.datePaiement = datePaiement; }
    public void setAgentNom(String agentNom) { this.agentNom = agentNom; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
