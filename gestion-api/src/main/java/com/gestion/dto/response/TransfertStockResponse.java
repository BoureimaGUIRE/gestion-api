package com.gestion.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public class TransfertStockResponse {

    private Long id;
    private String codeTransfert;
    private LocalDateTime dateTransfert;
    private Long succursaleSourceId;
    private String succursaleSourceCode;
    private String succursaleSourceNom;
    private Long succursaleDestinationId;
    private String succursaleDestinationCode;
    private String succursaleDestinationNom;
    private String statut;
    private String commentaire;
    private String creeParNom;
    private LocalDateTime createdAt;
    private LocalDateTime validatedAt;
    private String validatedByNom;
    private Long nombreLignes;
    private Long version;
    private List<TransfertStockLigneResponse> lignes;

    public Long getId() {
        return id;
    }

    public String getCodeTransfert() {
        return codeTransfert;
    }

    public LocalDateTime getDateTransfert() {
        return dateTransfert;
    }

    public Long getSuccursaleSourceId() {
        return succursaleSourceId;
    }

    public String getSuccursaleSourceCode() {
        return succursaleSourceCode;
    }

    public String getSuccursaleSourceNom() {
        return succursaleSourceNom;
    }

    public Long getSuccursaleDestinationId() {
        return succursaleDestinationId;
    }

    public String getSuccursaleDestinationCode() {
        return succursaleDestinationCode;
    }

    public String getSuccursaleDestinationNom() {
        return succursaleDestinationNom;
    }

    public String getStatut() {
        return statut;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public String getCreeParNom() {
        return creeParNom;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getValidatedAt() {
        return validatedAt;
    }

    public String getValidatedByNom() {
        return validatedByNom;
    }

    public Long getNombreLignes() {
        return nombreLignes;
    }

    public Long getVersion() {
        return version;
    }

    public List<TransfertStockLigneResponse> getLignes() {
        return lignes;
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

    public void setSuccursaleSourceId(Long succursaleSourceId) {
        this.succursaleSourceId = succursaleSourceId;
    }

    public void setSuccursaleSourceCode(String succursaleSourceCode) {
        this.succursaleSourceCode = succursaleSourceCode;
    }

    public void setSuccursaleSourceNom(String succursaleSourceNom) {
        this.succursaleSourceNom = succursaleSourceNom;
    }

    public void setSuccursaleDestinationId(Long succursaleDestinationId) {
        this.succursaleDestinationId = succursaleDestinationId;
    }

    public void setSuccursaleDestinationCode(String succursaleDestinationCode) {
        this.succursaleDestinationCode = succursaleDestinationCode;
    }

    public void setSuccursaleDestinationNom(String succursaleDestinationNom) {
        this.succursaleDestinationNom = succursaleDestinationNom;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public void setCreeParNom(String creeParNom) {
        this.creeParNom = creeParNom;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setValidatedAt(LocalDateTime validatedAt) {
        this.validatedAt = validatedAt;
    }

    public void setValidatedByNom(String validatedByNom) {
        this.validatedByNom = validatedByNom;
    }

    public void setNombreLignes(Long nombreLignes) {
        this.nombreLignes = nombreLignes;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public void setLignes(List<TransfertStockLigneResponse> lignes) {
        this.lignes = lignes;
    }
}
