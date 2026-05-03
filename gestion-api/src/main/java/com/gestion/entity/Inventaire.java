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
import jakarta.persistence.Version;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventaire")
public class Inventaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "succursale_id", nullable = false)
    private Succursale succursale;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(name = "date_inventaire", nullable = false)
    private LocalDate dateInventaire;

    @Column(name = "statut", nullable = false, length = 20)
    private String statut;

    @Column(name = "commentaire")
    private String commentaire;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "validated_by")
    private Agent validatedBy;

    @Column(name = "commentaire_validation")
    private String commentaireValidation;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Column(name = "ecarts_appliques", nullable = false)
    private Boolean ecartsAppliques = false;

    @Column(name = "ecarts_appliques_at")
    private LocalDateTime ecartsAppliquesAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ecarts_appliques_by")
    private Agent ecartsAppliquesBy;

    @Column(name = "commentaire_application_ecarts")
    private String commentaireApplicationEcarts;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public Long getId() { return id; }
    public Succursale getSuccursale() { return succursale; }
    public Agent getAgent() { return agent; }
    public LocalDate getDateInventaire() { return dateInventaire; }
    public String getStatut() { return statut; }
    public String getCommentaire() { return commentaire; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getValidatedAt() { return validatedAt; }
    public Agent getValidatedBy() { return validatedBy; }
    public String getCommentaireValidation() { return commentaireValidation; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public Boolean getEcartsAppliques() { return ecartsAppliques; }
    public LocalDateTime getEcartsAppliquesAt() { return ecartsAppliquesAt; }
    public Agent getEcartsAppliquesBy() { return ecartsAppliquesBy; }
    public String getCommentaireApplicationEcarts() { return commentaireApplicationEcarts; }
    public Long getVersion() { return version; }

    public void setId(Long id) { this.id = id; }
    public void setSuccursale(Succursale succursale) { this.succursale = succursale; }
    public void setAgent(Agent agent) { this.agent = agent; }
    public void setDateInventaire(LocalDate dateInventaire) { this.dateInventaire = dateInventaire; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setValidatedAt(LocalDateTime validatedAt) { this.validatedAt = validatedAt; }
    public void setValidatedBy(Agent validatedBy) { this.validatedBy = validatedBy; }
    public void setCommentaireValidation(String commentaireValidation) { this.commentaireValidation = commentaireValidation; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setEcartsAppliques(Boolean ecartsAppliques) { this.ecartsAppliques = ecartsAppliques; }
    public void setEcartsAppliquesAt(LocalDateTime ecartsAppliquesAt) { this.ecartsAppliquesAt = ecartsAppliquesAt; }
    public void setEcartsAppliquesBy(Agent ecartsAppliquesBy) { this.ecartsAppliquesBy = ecartsAppliquesBy; }
    public void setCommentaireApplicationEcarts(String commentaireApplicationEcarts) { this.commentaireApplicationEcarts = commentaireApplicationEcarts; }
    public void setVersion(Long version) { this.version = version; }
}
