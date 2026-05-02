package com.gestion.dto.response;

import java.util.List;

public class LoginResponse {

    private Long id;
    private String codeAgent;
    private String login;
    private String nom;
    private String prenom;
    private Integer roleId;
    private String roleCode;
    private String roleLibelle;
    private Long succursaleId;
    private String succursaleCode;
    private String succursaleNom;
    private Boolean actif;
    private List<String> permissions;
    private String tokenType;
    private String token;
    private Long expiresIn;
    private String message;

    public LoginResponse(Long id,
                         String codeAgent,
                         String login,
                         String nom,
                         String prenom,
                         Integer roleId,
                         String roleCode,
                         String roleLibelle,
                         Long succursaleId,
                         String succursaleCode,
                         String succursaleNom,
                         Boolean actif,
                         List<String> permissions,
                         String tokenType,
                         String token,
                         Long expiresIn,
                         String message) {
        this.id = id;
        this.codeAgent = codeAgent;
        this.login = login;
        this.nom = nom;
        this.prenom = prenom;
        this.roleId = roleId;
        this.roleCode = roleCode;
        this.roleLibelle = roleLibelle;
        this.succursaleId = succursaleId;
        this.succursaleCode = succursaleCode;
        this.succursaleNom = succursaleNom;
        this.actif = actif;
        this.permissions = permissions;
        this.tokenType = tokenType;
        this.token = token;
        this.expiresIn = expiresIn;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public String getCodeAgent() {
        return codeAgent;
    }

    public String getLogin() {
        return login;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public Integer getRoleId() {
        return roleId;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public String getRoleLibelle() {
        return roleLibelle;
    }

    public Long getSuccursaleId() {
        return succursaleId;
    }

    public String getSuccursaleCode() {
        return succursaleCode;
    }

    public String getSuccursaleNom() {
        return succursaleNom;
    }

    public Boolean getActif() {
        return actif;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getToken() {
        return token;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public String getMessage() {
        return message;
    }
}
