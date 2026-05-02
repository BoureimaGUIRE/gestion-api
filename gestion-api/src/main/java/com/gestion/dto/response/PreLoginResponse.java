package com.gestion.dto.response;

import java.util.List;

public class PreLoginResponse {

    private Long agentId;
    private String codeAgent;
    private String login;
    private String nom;
    private String prenom;
    private String roleCode;
    private List<SuccursaleResponse> succursalesActives;

    public PreLoginResponse(Long agentId,
                            String codeAgent,
                            String login,
                            String nom,
                            String prenom,
                            String roleCode,
                            List<SuccursaleResponse> succursalesActives) {
        this.agentId = agentId;
        this.codeAgent = codeAgent;
        this.login = login;
        this.nom = nom;
        this.prenom = prenom;
        this.roleCode = roleCode;
        this.succursalesActives = succursalesActives;
    }

    public Long getAgentId() {
        return agentId;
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

    public String getRoleCode() {
        return roleCode;
    }

    public List<SuccursaleResponse> getSuccursalesActives() {
        return succursalesActives;
    }
}
