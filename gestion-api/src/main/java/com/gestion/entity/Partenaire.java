package com.gestion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "partenaire")
public class Partenaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_partenaire", nullable = false, unique = true, updatable = false, length = 100)
    private String codePartenaire;

    @Column(name = "nom", nullable = false, length = 150)
    private String nom;

    @Column(name = "telephone_1", nullable = false, length = 50)
    private String telephone1;

    @Column(name = "telephone_2", length = 50)
    private String telephone2;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "ifu", length = 50)
    private String ifu;

    @Column(name = "rccm", length = 100)
    private String rccm;

    @Column(name = "adresse")
    private String adresse;

    @Column(name = "type_partenaire", nullable = false, length = 20)
    private String typePartenaire;

    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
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
