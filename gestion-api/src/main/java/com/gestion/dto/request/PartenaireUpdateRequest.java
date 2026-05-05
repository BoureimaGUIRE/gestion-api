package com.gestion.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PartenaireUpdateRequest {

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 150, message = "Le nom ne doit pas dépasser 150 caractères")
    private String nom;

    @NotBlank(message = "Le téléphone 1 est obligatoire")
    @Size(max = 50, message = "Le téléphone 1 ne doit pas dépasser 50 caractères")
    private String telephone1;

    @Size(max = 50, message = "Le téléphone 2 ne doit pas dépasser 50 caractères")
    private String telephone2;

    @Email(message = "Email invalide")
    @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères")
    private String email;

    @Size(max = 50, message = "L'IFU ne doit pas dépasser 50 caractères")
    private String ifu;

    @Size(max = 100, message = "Le RCCM ne doit pas dépasser 100 caractères")
    private String rccm;

    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères")
    private String adresse;

    @NotBlank(message = "Le type partenaire est obligatoire")
    private String typePartenaire;

    private Boolean actif;

    public String getNom() {
        return nom;
    }

    public String getTelephone1() {
        return telephone1;
    }

    public String getTelephone2() {
        return telephone2;
    }

    public String getEmail() {
        return email;
    }

    public String getIfu() {
        return ifu;
    }

    public String getRccm() {
        return rccm;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getTypePartenaire() {
        return typePartenaire;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setTelephone1(String telephone1) {
        this.telephone1 = telephone1;
    }

    public void setTelephone2(String telephone2) {
        this.telephone2 = telephone2;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setIfu(String ifu) {
        this.ifu = ifu;
    }

    public void setRccm(String rccm) {
        this.rccm = rccm;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public void setTypePartenaire(String typePartenaire) {
        this.typePartenaire = typePartenaire;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }
}
