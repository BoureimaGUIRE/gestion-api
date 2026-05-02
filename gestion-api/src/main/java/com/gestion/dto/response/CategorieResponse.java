package com.gestion.dto.response;

public class CategorieResponse {

    private Integer id;
    private String code;
    private String libelle;
    private Boolean actif;

    public Integer getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getLibelle() {
        return libelle;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }
}
