package com.gestion.dto.request;

import jakarta.validation.constraints.NotBlank;

public class PermissionCreateRequest {

    @NotBlank(message = "Le code est obligatoire")
    private String code;

    @NotBlank(message = "Le libelle est obligatoire")
    private String libelle;

    private String module;

    public String getCode() {
        return code;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getModule() {
        return module;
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
}
