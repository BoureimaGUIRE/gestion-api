package com.gestion.dto.response;

import java.util.List;

public class RoleResponse {

    private Integer id;
    private String code;
    private String libelle;
    private List<String> permissions;

    public RoleResponse(Integer id, String code, String libelle, List<String> permissions) {
        this.id = id;
        this.code = code;
        this.libelle = libelle;
        this.permissions = permissions;
    }

    public Integer getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getLibelle() {
        return libelle;
    }

    public List<String> getPermissions() {
        return permissions;
    }
}
