package com.gestion.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AgentUpdateRequest {

    @NotBlank(message = "Le code agent est obligatoire")
    private String codeAgent;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prenom est obligatoire")
    private String prenom;

    @NotBlank(message = "Le login est obligatoire")
    private String login;

    private String password;

    @NotNull(message = "Le role est obligatoire")
    private Integer roleId;

    private Long succursaleId;
    private Boolean actif;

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

    public String getPassword() {
        return password;
    }

    public Integer getRoleId() {
        return roleId;
    }

    public Long getSuccursaleId() {
        return succursaleId;
    }

    public Boolean getActif() {
        return actif;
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

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }

    public void setSuccursaleId(Long succursaleId) {
        this.succursaleId = succursaleId;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }
}
