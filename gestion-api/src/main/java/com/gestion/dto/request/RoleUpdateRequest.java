package com.gestion.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class RoleUpdateRequest {

    @NotBlank(message = "Le code est obligatoire")
    private String code;

    @NotBlank(message = "Le libelle est obligatoire")
    private String libelle;

    private List<Integer> permissionIds;

    public String getCode() {
        return code;
    }

    public String getLibelle() {
        return libelle;
    }

    public List<Integer> getPermissionIds() {
        return permissionIds;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public void setPermissionIds(List<Integer> permissionIds) {
        this.permissionIds = permissionIds;
    }
}
