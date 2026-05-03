package com.gestion.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class InventaireCorrectionResponse {
    private Long id;
    private Long inventaireId;
    private LocalDate dateInventaire;
    private String succursaleNom;
    private String demandeParNom;
    private LocalDateTime dateDemande;
    private String motif;
    private String statut;
    private String traiteParNom;
    private LocalDateTime dateTraitement;
    private String commentaireTraitement;
    private String typeCorrection;
    private String priorite;
    private Long totalLignes;
    private List<InventaireCorrectionLigneResponse> lignes;

    public Long getId() { return id; }
    public Long getInventaireId() { return inventaireId; }
    public LocalDate getDateInventaire() { return dateInventaire; }
    public String getSuccursaleNom() { return succursaleNom; }
    public String getDemandeParNom() { return demandeParNom; }
    public LocalDateTime getDateDemande() { return dateDemande; }
    public String getMotif() { return motif; }
    public String getStatut() { return statut; }
    public String getTraiteParNom() { return traiteParNom; }
    public LocalDateTime getDateTraitement() { return dateTraitement; }
    public String getCommentaireTraitement() { return commentaireTraitement; }
    public String getTypeCorrection() { return typeCorrection; }
    public String getPriorite() { return priorite; }
    public Long getTotalLignes() { return totalLignes; }
    public List<InventaireCorrectionLigneResponse> getLignes() { return lignes; }

    public void setId(Long id) { this.id = id; }
    public void setInventaireId(Long inventaireId) { this.inventaireId = inventaireId; }
    public void setDateInventaire(LocalDate dateInventaire) { this.dateInventaire = dateInventaire; }
    public void setSuccursaleNom(String succursaleNom) { this.succursaleNom = succursaleNom; }
    public void setDemandeParNom(String demandeParNom) { this.demandeParNom = demandeParNom; }
    public void setDateDemande(LocalDateTime dateDemande) { this.dateDemande = dateDemande; }
    public void setMotif(String motif) { this.motif = motif; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setTraiteParNom(String traiteParNom) { this.traiteParNom = traiteParNom; }
    public void setDateTraitement(LocalDateTime dateTraitement) { this.dateTraitement = dateTraitement; }
    public void setCommentaireTraitement(String commentaireTraitement) { this.commentaireTraitement = commentaireTraitement; }
    public void setTypeCorrection(String typeCorrection) { this.typeCorrection = typeCorrection; }
    public void setPriorite(String priorite) { this.priorite = priorite; }
    public void setTotalLignes(Long totalLignes) { this.totalLignes = totalLignes; }
    public void setLignes(List<InventaireCorrectionLigneResponse> lignes) { this.lignes = lignes; }
}
