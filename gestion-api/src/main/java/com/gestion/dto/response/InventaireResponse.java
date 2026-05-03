package com.gestion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class InventaireResponse {
    private Long id;
    private Long succursaleId;
    private String succursaleCode;
    private String succursaleNom;
    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private LocalDate dateInventaire;
    private String statut;
    private String commentaire;
    private LocalDateTime createdAt;
    private LocalDateTime validatedAt;
    private String validatedByNom;
    private Boolean ecartsAppliques;
    private LocalDateTime ecartsAppliquesAt;
    private String ecartsAppliquesByNom;
    private String commentaireValidation;
    private String commentaireApplicationEcarts;
    private Long totalLignes;
    private BigDecimal totalEcarts;
    private BigDecimal totalEcartsPositifs;
    private BigDecimal totalEcartsNegatifs;
    private Long version;

    public Long getId() { return id; }
    public Long getSuccursaleId() { return succursaleId; }
    public String getSuccursaleCode() { return succursaleCode; }
    public String getSuccursaleNom() { return succursaleNom; }
    public Long getAgentId() { return agentId; }
    public String getAgentNom() { return agentNom; }
    public String getAgentPrenom() { return agentPrenom; }
    public LocalDate getDateInventaire() { return dateInventaire; }
    public String getStatut() { return statut; }
    public String getCommentaire() { return commentaire; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getValidatedAt() { return validatedAt; }
    public String getValidatedByNom() { return validatedByNom; }
    public Boolean getEcartsAppliques() { return ecartsAppliques; }
    public LocalDateTime getEcartsAppliquesAt() { return ecartsAppliquesAt; }
    public String getEcartsAppliquesByNom() { return ecartsAppliquesByNom; }
    public String getCommentaireValidation() { return commentaireValidation; }
    public String getCommentaireApplicationEcarts() { return commentaireApplicationEcarts; }
    public Long getTotalLignes() { return totalLignes; }
    public BigDecimal getTotalEcarts() { return totalEcarts; }
    public BigDecimal getTotalEcartsPositifs() { return totalEcartsPositifs; }
    public BigDecimal getTotalEcartsNegatifs() { return totalEcartsNegatifs; }
    public Long getVersion() { return version; }

    public void setId(Long id) { this.id = id; }
    public void setSuccursaleId(Long succursaleId) { this.succursaleId = succursaleId; }
    public void setSuccursaleCode(String succursaleCode) { this.succursaleCode = succursaleCode; }
    public void setSuccursaleNom(String succursaleNom) { this.succursaleNom = succursaleNom; }
    public void setAgentId(Long agentId) { this.agentId = agentId; }
    public void setAgentNom(String agentNom) { this.agentNom = agentNom; }
    public void setAgentPrenom(String agentPrenom) { this.agentPrenom = agentPrenom; }
    public void setDateInventaire(LocalDate dateInventaire) { this.dateInventaire = dateInventaire; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setValidatedAt(LocalDateTime validatedAt) { this.validatedAt = validatedAt; }
    public void setValidatedByNom(String validatedByNom) { this.validatedByNom = validatedByNom; }
    public void setEcartsAppliques(Boolean ecartsAppliques) { this.ecartsAppliques = ecartsAppliques; }
    public void setEcartsAppliquesAt(LocalDateTime ecartsAppliquesAt) { this.ecartsAppliquesAt = ecartsAppliquesAt; }
    public void setEcartsAppliquesByNom(String ecartsAppliquesByNom) { this.ecartsAppliquesByNom = ecartsAppliquesByNom; }
    public void setCommentaireValidation(String commentaireValidation) { this.commentaireValidation = commentaireValidation; }
    public void setCommentaireApplicationEcarts(String commentaireApplicationEcarts) { this.commentaireApplicationEcarts = commentaireApplicationEcarts; }
    public void setTotalLignes(Long totalLignes) { this.totalLignes = totalLignes; }
    public void setTotalEcarts(BigDecimal totalEcarts) { this.totalEcarts = totalEcarts; }
    public void setTotalEcartsPositifs(BigDecimal totalEcartsPositifs) { this.totalEcartsPositifs = totalEcartsPositifs; }
    public void setTotalEcartsNegatifs(BigDecimal totalEcartsNegatifs) { this.totalEcartsNegatifs = totalEcartsNegatifs; }
    public void setVersion(Long version) { this.version = version; }
}
