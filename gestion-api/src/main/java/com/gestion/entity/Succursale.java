package com.gestion.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "succursale")
public class Succursale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_succursale", nullable = false, unique = true, length = 100)
    private String codeSuccursale;

    @Column(name = "nom", nullable = false, length = 200)
    private String nom;

    @Column(name = "quartier", length = 100)
    private String quartier;

    @Column(name = "ville", length = 100)
    private String ville;

    @Column(name = "telephone", length = 50)
    private String telephone;

    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public Long getId() { return id; }
    public String getCodeSuccursale() { return codeSuccursale; }
    public String getNom() { return nom; }
    public String getQuartier() { return quartier; }
    public String getVille() { return ville; }
    public String getTelephone() { return telephone; }
    public Boolean getActif() { return actif; }
    public Long getVersion() { return version; }

    public void setId(Long id) { this.id = id; }
    public void setCodeSuccursale(String codeSuccursale) { this.codeSuccursale = codeSuccursale; }
    public void setNom(String nom) { this.nom = nom; }
    public void setQuartier(String quartier) { this.quartier = quartier; }
    public void setVille(String ville) { this.ville = ville; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setActif(Boolean actif) { this.actif = actif; }
    public void setVersion(Long version) { this.version = version; }
}