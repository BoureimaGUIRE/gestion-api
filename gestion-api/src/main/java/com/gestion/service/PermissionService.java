package com.gestion.service;

import com.gestion.dto.request.PermissionCreateRequest;
import com.gestion.dto.request.PermissionUpdateRequest;
import com.gestion.dto.response.PermissionResponse;
import com.gestion.entity.Permission;
import com.gestion.repository.PermissionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PermissionService {

    private final PermissionRepository permissionRepository;

    public PermissionService(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    public List<PermissionResponse> getAll(boolean includeInactive) {
        List<Permission> permissions = includeInactive
                ? permissionRepository.findAll()
                : permissionRepository.findByActifTrue();

        return permissions.stream()
                .map(this::toResponse)
                .toList();
    }

    public PermissionResponse getById(Integer id) {
        return toResponse(findById(id));
    }

    public PermissionResponse create(PermissionCreateRequest request) {
        String code = normalizeRequired(request.getCode());
        ensureCodeUnique(code, null);

        Permission permission = new Permission();
        permission.setCode(code);
        permission.setLibelle(normalizeRequired(request.getLibelle()));
        permission.setModule(normalizeOptional(request.getModule()));
        permission.setActif(true);

        return toResponse(permissionRepository.save(permission));
    }

    public PermissionResponse update(Integer id, PermissionUpdateRequest request) {
        Permission permission = findById(id);
        String code = normalizeRequired(request.getCode());
        ensureCodeUnique(code, id);

        permission.setCode(code);
        permission.setLibelle(normalizeRequired(request.getLibelle()));
        permission.setModule(normalizeOptional(request.getModule()));

        if (request.getActif() != null) {
            permission.setActif(request.getActif());
        }

        return toResponse(permissionRepository.save(permission));
    }

    public void delete(Integer id) {
        Permission permission = findById(id);
        permission.setActif(false);
        permissionRepository.save(permission);
    }

    private Permission findById(Integer id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Permission introuvable"));
    }

    private void ensureCodeUnique(String code, Integer currentId) {
        permissionRepository.findByCode(code)
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Le code permission existe deja");
                });
    }

    private PermissionResponse toResponse(Permission permission) {
        PermissionResponse response = new PermissionResponse();
        response.setId(permission.getId());
        response.setCode(permission.getCode());
        response.setLibelle(permission.getLibelle());
        response.setModule(permission.getModule());
        response.setActif(permission.getActif());
        return response;
    }

    private String normalizeRequired(String value) {
        return value == null ? null : value.trim();
    }

    private String normalizeOptional(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
