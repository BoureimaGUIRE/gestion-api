package com.gestion.dto.request;

import jakarta.validation.constraints.NotBlank;

public class PermissionUpdateRequest {

    @NotBlank(message = "Le code est obligatoire")
    private String code;

    @NotBlank(message = "Le libelle est obligatoire")
    private String libelle;

    private String module;
    private Boolean actif;

    public String getCode() {
        return code;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getModule() {
        return module;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }
}
