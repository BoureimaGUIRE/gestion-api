package com.gestion.dto.response;

import java.time.LocalDateTime;

public class AgentResponse {

    private Long id;
    private String codeAgent;
    private String nom;
    private String prenom;
    private String login;
    private Boolean actif;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer roleId;
    private Long succursaleId;

    public AgentResponse() {
    }

    public Long getId() {
        return id;
    }

    public String getCodeAgent() {
        return codeAgent;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getLogin() {
        return login;
    }

    public Boolean getActif() {
        return actif;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Integer getRoleId() {
        return roleId;
    }

    public Long getSuccursaleId() {
        return succursaleId;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCodeAgent(String codeAgent) {
        this.codeAgent = codeAgent;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }

    public void setSuccursaleId(Long succursaleId) {
        this.succursaleId = succursaleId;
    }
}