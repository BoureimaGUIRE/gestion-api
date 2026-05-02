package com.gestion.dto.response;

public class SuccursaleResponse {

    private Long id;
    private String codeSuccursale;
    private String nom;
    private String quartier;
    private String ville;
    private String telephone;
    private Boolean actif;
    private Long version;

    public Long getId() {
        return id;
    }

    public String getCodeSuccursale() {
        return codeSuccursale;
    }

    public String getNom() {
        return nom;
    }

    public String getQuartier() {
        return quartier;
    }

    public String getVille() {
        return ville;
    }

    public String getTelephone() {
        return telephone;
    }

    public Boolean getActif() {
        return actif;
    }

    public Long getVersion() {
        return version;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCodeSuccursale(String codeSuccursale) {
        this.codeSuccursale = codeSuccursale;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setQuartier(String quartier) {
        this.quartier = quartier;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
