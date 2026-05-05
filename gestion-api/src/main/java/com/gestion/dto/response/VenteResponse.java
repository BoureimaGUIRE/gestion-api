package com.gestion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class VenteResponse {
    private Long id;
    private String codeVente;
    private LocalDateTime dateVente;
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
    private Long partenaireId;
    private String partenaireCode;
    private String partenaireNom;
    private BigDecimal montantTotal;
    private BigDecimal montantPaye;
    private BigDecimal montantRestant;
    private BigDecimal remise;
    private String commentaire;
    private LocalDateTime validatedAt;
    private String validatedByNom;
    private Long totalLignes;
    private List<VenteLigneResponse> lignes;
    private List<PaiementVenteResponse> paiements;
    private Long version;

    public Long getId() { return id; }
    public String getCodeVente() { return codeVente; }
    public LocalDateTime getDateVente() { return dateVente; }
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
    public Long getPartenaireId() { return partenaireId; }
    public String getPartenaireCode() { return partenaireCode; }
    public String getPartenaireNom() { return partenaireNom; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public BigDecimal getMontantPaye() { return montantPaye; }
    public BigDecimal getMontantRestant() { return montantRestant; }
    public BigDecimal getRemise() { return remise; }
    public String getCommentaire() { return commentaire; }
    public LocalDateTime getValidatedAt() { return validatedAt; }
    public String getValidatedByNom() { return validatedByNom; }
    public Long getTotalLignes() { return totalLignes; }
    public List<VenteLigneResponse> getLignes() { return lignes; }
    public List<PaiementVenteResponse> getPaiements() { return paiements; }
    public Long getVersion() { return version; }
    public void setId(Long id) { this.id = id; }
    public void setCodeVente(String codeVente) { this.codeVente = codeVente; }
    public void setDateVente(LocalDateTime dateVente) { this.dateVente = dateVente; }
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
    public void setPartenaireId(Long partenaireId) { this.partenaireId = partenaireId; }
    public void setPartenaireCode(String partenaireCode) { this.partenaireCode = partenaireCode; }
    public void setPartenaireNom(String partenaireNom) { this.partenaireNom = partenaireNom; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }
    public void setMontantPaye(BigDecimal montantPaye) { this.montantPaye = montantPaye; }
    public void setMontantRestant(BigDecimal montantRestant) { this.montantRestant = montantRestant; }
    public void setRemise(BigDecimal remise) { this.remise = remise; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    public void setValidatedAt(LocalDateTime validatedAt) { this.validatedAt = validatedAt; }
    public void setValidatedByNom(String validatedByNom) { this.validatedByNom = validatedByNom; }
    public void setTotalLignes(Long totalLignes) { this.totalLignes = totalLignes; }
    public void setLignes(List<VenteLigneResponse> lignes) { this.lignes = lignes; }
    public void setPaiements(List<PaiementVenteResponse> paiements) { this.paiements = paiements; }
    public void setVersion(Long version) { this.version = version; }
}
