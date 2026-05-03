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

import java.time.LocalDateTime;

@Entity
@Table(name = "transfert_stock")
public class TransfertStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_transfert", unique = true, updatable = false, length = 100)
    private String codeTransfert;

    @Column(name = "date_transfert", nullable = false)
    private LocalDateTime dateTransfert;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(name = "commentaire")
    private String commentaire;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "succursale_source_id", nullable = false)
    private Succursale succursaleSource;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "succursale_destination_id", nullable = false)
    private Succursale succursaleDestination;

    @Column(name = "statut", nullable = false, length = 20)
    private String statut;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "validated_by")
    private Agent validatedBy;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public Long getId() {
        return id;
    }

    public String getCodeTransfert() {
        return codeTransfert;
    }

    public LocalDateTime getDateTransfert() {
        return dateTransfert;
    }

    public Agent getAgent() {
        return agent;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public Succursale getSuccursaleSource() {
        return succursaleSource;
    }

    public Succursale getSuccursaleDestination() {
        return succursaleDestination;
    }

    public String getStatut() {
        return statut;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getValidatedAt() {
        return validatedAt;
    }

    public Agent getValidatedBy() {
        return validatedBy;
    }

    public Long getVersion() {
        return version;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCodeTransfert(String codeTransfert) {
        this.codeTransfert = codeTransfert;
    }

    public void setDateTransfert(LocalDateTime dateTransfert) {
        this.dateTransfert = dateTransfert;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public void setSuccursaleSource(Succursale succursaleSource) {
        this.succursaleSource = succursaleSource;
    }

    public void setSuccursaleDestination(Succursale succursaleDestination) {
        this.succursaleDestination = succursaleDestination;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setValidatedAt(LocalDateTime validatedAt) {
        this.validatedAt = validatedAt;
    }

    public void setValidatedBy(Agent validatedBy) {
        this.validatedBy = validatedBy;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
