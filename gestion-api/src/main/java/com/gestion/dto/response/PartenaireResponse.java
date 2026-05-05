package com.gestion.dto.response;

import java.time.LocalDateTime;

public class PartenaireResponse {

    private Long id;
    private String codePartenaire;
    private String nom;
    private String telephone1;
    private String telephone2;
    private String email;
    private String ifu;
    private String rccm;
    private String adresse;
    private String typePartenaire;
    private String typePartenaireLibelle;
    private Boolean actif;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public String getCodePartenaire() {
        return codePartenaire;
    }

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

    public String getTypePartenaireLibelle() {
        return typePartenaireLibelle;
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

    public void setId(Long id) {
        this.id = id;
    }

    public void setCodePartenaire(String codePartenaire) {
        this.codePartenaire = codePartenaire;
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

    public void setTypePartenaireLibelle(String typePartenaireLibelle) {
        this.typePartenaireLibelle = typePartenaireLibelle;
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
}
