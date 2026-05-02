package com.gestion.dto.request;

import jakarta.validation.constraints.NotBlank;

public class SuccursaleUpdateRequest {

    @NotBlank(message = "Le code succursale est obligatoire")
    private String codeSuccursale;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    private String quartier;
    private String ville;
    private String telephone;
    private Boolean actif;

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
}
