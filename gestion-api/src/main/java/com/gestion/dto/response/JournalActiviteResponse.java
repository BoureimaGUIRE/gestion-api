package com.gestion.dto.response;

import java.time.LocalDateTime;

public class JournalActiviteResponse {

    private Long id;
    private LocalDateTime dateAction;
    private Long agentId;
    private String nomUtilisateur;
    private Long succursaleId;
    private String succursaleNom;
    private String module;
    private String action;
    private String entity;
    private Long entityId;
    private String tableCible;
    private Long cibleId;
    private String referenceCible;
    private String description;
    private String statut;
    private String niveau;

    public Long getId() { return id; }
    public LocalDateTime getDateAction() { return dateAction; }
    public Long getAgentId() { return agentId; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public Long getSuccursaleId() { return succursaleId; }
    public String getSuccursaleNom() { return succursaleNom; }
    public String getModule() { return module; }
    public String getAction() { return action; }
    public String getEntity() { return entity; }
    public Long getEntityId() { return entityId; }
    public String getTableCible() { return tableCible; }
    public Long getCibleId() { return cibleId; }
    public String getReferenceCible() { return referenceCible; }
    public String getDescription() { return description; }
    public String getStatut() { return statut; }
    public String getNiveau() { return niveau; }

    public void setId(Long id) { this.id = id; }
    public void setDateAction(LocalDateTime dateAction) { this.dateAction = dateAction; }
    public void setAgentId(Long agentId) { this.agentId = agentId; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }
    public void setSuccursaleId(Long succursaleId) { this.succursaleId = succursaleId; }
    public void setSuccursaleNom(String succursaleNom) { this.succursaleNom = succursaleNom; }
    public void setModule(String module) { this.module = module; }
    public void setAction(String action) { this.action = action; }
    public void setEntity(String entity) { this.entity = entity; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }
    public void setTableCible(String tableCible) { this.tableCible = tableCible; }
    public void setCibleId(Long cibleId) { this.cibleId = cibleId; }
    public void setReferenceCible(String referenceCible) { this.referenceCible = referenceCible; }
    public void setDescription(String description) { this.description = description; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
}
