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
@Table(name = "journal_activite")
public class JournalActivite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @Column(name = "action")
    private String action;

    @Column(name = "date_action", nullable = false)
    private LocalDateTime dateAction;

    @Column(name = "nom_utilisateur", length = 150)
    private String nomUtilisateur;

    @Column(name = "role_id")
    private Long roleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "succursale_id")
    private Succursale succursale;

    @Column(name = "module", nullable = false, length = 100)
    private String module;

    @Column(name = "entity", length = 100)
    private String entity;

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "table_cible", length = 100)
    private String tableCible;

    @Column(name = "cible_id")
    private Long cibleId;

    @Column(name = "reference_cible", length = 150)
    private String referenceCible;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "ancienne_valeur", columnDefinition = "LONGTEXT")
    private String ancienneValeur;

    @Column(name = "nouvelle_valeur", columnDefinition = "LONGTEXT")
    private String nouvelleValeur;

    @Column(name = "data", columnDefinition = "LONGTEXT")
    private String data;

    @Column(name = "statut", nullable = false, length = 30)
    private String statut;

    @Column(name = "niveau", nullable = false, length = 20)
    private String niveau;

    @Column(name = "adresse_ip", length = 45)
    private String adresseIp;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "session_id", length = 100)
    private String sessionId;

    public Long getId() { return id; }
    public Agent getAgent() { return agent; }
    public String getAction() { return action; }
    public LocalDateTime getDateAction() { return dateAction; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public Long getRoleId() { return roleId; }
    public Succursale getSuccursale() { return succursale; }
    public String getModule() { return module; }
    public String getEntity() { return entity; }
    public Long getEntityId() { return entityId; }
    public String getTableCible() { return tableCible; }
    public Long getCibleId() { return cibleId; }
    public String getReferenceCible() { return referenceCible; }
    public String getDescription() { return description; }
    public String getAncienneValeur() { return ancienneValeur; }
    public String getNouvelleValeur() { return nouvelleValeur; }
    public String getData() { return data; }
    public String getStatut() { return statut; }
    public String getNiveau() { return niveau; }
    public String getAdresseIp() { return adresseIp; }
    public String getUserAgent() { return userAgent; }
    public String getSessionId() { return sessionId; }

    public void setId(Long id) { this.id = id; }
    public void setAgent(Agent agent) { this.agent = agent; }
    public void setAction(String action) { this.action = action; }
    public void setDateAction(LocalDateTime dateAction) { this.dateAction = dateAction; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }
    public void setSuccursale(Succursale succursale) { this.succursale = succursale; }
    public void setModule(String module) { this.module = module; }
    public void setEntity(String entity) { this.entity = entity; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }
    public void setTableCible(String tableCible) { this.tableCible = tableCible; }
    public void setCibleId(Long cibleId) { this.cibleId = cibleId; }
    public void setReferenceCible(String referenceCible) { this.referenceCible = referenceCible; }
    public void setDescription(String description) { this.description = description; }
    public void setAncienneValeur(String ancienneValeur) { this.ancienneValeur = ancienneValeur; }
    public void setNouvelleValeur(String nouvelleValeur) { this.nouvelleValeur = nouvelleValeur; }
    public void setData(String data) { this.data = data; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
    public void setAdresseIp(String adresseIp) { this.adresseIp = adresseIp; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}
