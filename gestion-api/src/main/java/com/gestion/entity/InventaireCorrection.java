package com.gestion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventaire_correction")
public class InventaireCorrection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "inventaire_id", nullable = false)
    private Inventaire inventaire;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "demande_par_agent_id", nullable = false)
    private Agent demandeParAgent;

    @Column(name = "date_demande", insertable = false, updatable = false)
    private LocalDateTime dateDemande;

    @Column(name = "motif", nullable = false)
    private String motif;

    @Column(name = "statut", nullable = false, length = 20)
    private String statut;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "traite_par_agent_id")
    private Agent traiteParAgent;

    @Column(name = "date_traitement")
    private LocalDateTime dateTraitement;

    @Column(name = "commentaire_traitement")
    private String commentaireTraitement;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Column(name = "type_correction", length = 30)
    private String typeCorrection;

    @Column(name = "priorite", nullable = false, length = 20)
    private String priorite;

    public Long getId() { return id; }
    public Inventaire getInventaire() { return inventaire; }
    public Agent getDemandeParAgent() { return demandeParAgent; }
    public LocalDateTime getDateDemande() { return dateDemande; }
    public String getMotif() { return motif; }
    public String getStatut() { return statut; }
    public Agent getTraiteParAgent() { return traiteParAgent; }
    public LocalDateTime getDateTraitement() { return dateTraitement; }
    public String getCommentaireTraitement() { return commentaireTraitement; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getTypeCorrection() { return typeCorrection; }
    public String getPriorite() { return priorite; }

    public void setId(Long id) { this.id = id; }
    public void setInventaire(Inventaire inventaire) { this.inventaire = inventaire; }
    public void setDemandeParAgent(Agent demandeParAgent) { this.demandeParAgent = demandeParAgent; }
    public void setDateDemande(LocalDateTime dateDemande) { this.dateDemande = dateDemande; }
    public void setMotif(String motif) { this.motif = motif; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setTraiteParAgent(Agent traiteParAgent) { this.traiteParAgent = traiteParAgent; }
    public void setDateTraitement(LocalDateTime dateTraitement) { this.dateTraitement = dateTraitement; }
    public void setCommentaireTraitement(String commentaireTraitement) { this.commentaireTraitement = commentaireTraitement; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setTypeCorrection(String typeCorrection) { this.typeCorrection = typeCorrection; }
    public void setPriorite(String priorite) { this.priorite = priorite; }
}
