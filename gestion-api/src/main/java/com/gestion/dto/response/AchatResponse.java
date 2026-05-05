package com.gestion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AchatResponse {
    private Long id;
    private String codeAchat;
    private LocalDateTime dateAchat;
    private String statut;
    private String statutLibelle;
    private String modePaiement;
    private String modePaiementLibelle;
    private Long succursaleId;
    private String succursaleCode;
    private String succursaleNom;
    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private Long fournisseurId;
    private String fournisseurCode;
    private String fournisseurNom;
    private BigDecimal montantTotal;
    private BigDecimal montantPaye;
    private BigDecimal montantRestant;
    private BigDecimal remise;
    private String commentaire;
    private LocalDateTime validatedAt;
    private String validatedByNom;
    private Long totalLignes;
    private List<AchatLigneResponse> lignes;
    private List<PaiementAchatResponse> paiements;
    private Long version;

    public Long getId() { return id; }
    public String getCodeAchat() { return codeAchat; }
    public LocalDateTime getDateAchat() { return dateAchat; }
    public String getStatut() { return statut; }
    public String getStatutLibelle() { return statutLibelle; }
    public String getModePaiement() { return modePaiement; }
    public String getModePaiementLibelle() { return modePaiementLibelle; }
    public Long getSuccursaleId() { return succursaleId; }
    public String getSuccursaleCode() { return succursaleCode; }
    public String getSuccursaleNom() { return succursaleNom; }
    public Long getAgentId() { return agentId; }
    public String getAgentNom() { return agentNom; }
    public String getAgentPrenom() { return agentPrenom; }
    public Long getFournisseurId() { return fournisseurId; }
    public String getFournisseurCode() { return fournisseurCode; }
    public String getFournisseurNom() { return fournisseurNom; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public BigDecimal getMontantPaye() { return montantPaye; }
    public BigDecimal getMontantRestant() { return montantRestant; }
    public BigDecimal getRemise() { return remise; }
    public String getCommentaire() { return commentaire; }
    public LocalDateTime getValidatedAt() { return validatedAt; }
    public String getValidatedByNom() { return validatedByNom; }
    public Long getTotalLignes() { return totalLignes; }
    public List<AchatLigneResponse> getLignes() { return lignes; }
    public List<PaiementAchatResponse> getPaiements() { return paiements; }
    public Long getVersion() { return version; }
    public void setId(Long id) { this.id = id; }
    public void setCodeAchat(String codeAchat) { this.codeAchat = codeAchat; }
    public void setDateAchat(LocalDateTime dateAchat) { this.dateAchat = dateAchat; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setStatutLibelle(String statutLibelle) { this.statutLibelle = statutLibelle; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public void setModePaiementLibelle(String modePaiementLibelle) { this.modePaiementLibelle = modePaiementLibelle; }
    public void setSuccursaleId(Long succursaleId) { this.succursaleId = succursaleId; }
    public void setSuccursaleCode(String succursaleCode) { this.succursaleCode = succursaleCode; }
    public void setSuccursaleNom(String succursaleNom) { this.succursaleNom = succursaleNom; }
    public void setAgentId(Long agentId) { this.agentId = agentId; }
    public void setAgentNom(String agentNom) { this.agentNom = agentNom; }
    public void setAgentPrenom(String agentPrenom) { this.agentPrenom = agentPrenom; }
    public void setFournisseurId(Long fournisseurId) { this.fournisseurId = fournisseurId; }
    public void setFournisseurCode(String fournisseurCode) { this.fournisseurCode = fournisseurCode; }
    public void setFournisseurNom(String fournisseurNom) { this.fournisseurNom = fournisseurNom; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }
    public void setMontantPaye(BigDecimal montantPaye) { this.montantPaye = montantPaye; }
    public void setMontantRestant(BigDecimal montantRestant) { this.montantRestant = montantRestant; }
    public void setRemise(BigDecimal remise) { this.remise = remise; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    public void setValidatedAt(LocalDateTime validatedAt) { this.validatedAt = validatedAt; }
    public void setValidatedByNom(String validatedByNom) { this.validatedByNom = validatedByNom; }
    public void setTotalLignes(Long totalLignes) { this.totalLignes = totalLignes; }
    public void setLignes(List<AchatLigneResponse> lignes) { this.lignes = lignes; }
    public void setPaiements(List<PaiementAchatResponse> paiements) { this.paiements = paiements; }
    public void setVersion(Long version) { this.version = version; }
}
