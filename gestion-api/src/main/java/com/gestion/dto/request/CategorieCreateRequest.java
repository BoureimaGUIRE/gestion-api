package com.gestion.dto.request;

import jakarta.validation.constraints.NotBlank;

public class CategorieCreateRequest {

    private String code;

    @NotBlank(message = "Le libelle est obligatoire")
    private String libelle;

    public String getCode() {
        return code;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }
}
