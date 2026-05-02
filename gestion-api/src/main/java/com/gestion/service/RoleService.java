package com.gestion.service;

import com.gestion.dto.request.RoleCreateRequest;
import com.gestion.dto.request.RoleUpdateRequest;
import com.gestion.dto.response.RoleResponse;
import com.gestion.entity.Permission;
import com.gestion.entity.Role;
import com.gestion.repository.PermissionRepository;
import com.gestion.repository.RoleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RoleService(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    public List<RoleResponse> getAll() {
        return roleRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public RoleResponse getById(Integer id) {
        return toResponse(findById(id));
    }

    public RoleResponse create(RoleCreateRequest request) {
        String code = normalizeRequired(request.getCode());
        ensureCodeUnique(code, null);

        Role role = new Role();
        role.setCode(code);
        role.setLibelle(normalizeRequired(request.getLibelle()));
        role.setPermissions(findPermissions(request.getPermissionIds()));

        return toResponse(roleRepository.save(role));
    }

    public RoleResponse update(Integer id, RoleUpdateRequest request) {
        Role role = findById(id);
        String code = normalizeRequired(request.getCode());
        ensureCodeUnique(code, id);

        role.setCode(code);
        role.setLibelle(normalizeRequired(request.getLibelle()));
        role.setPermissions(findPermissions(request.getPermissionIds()));

        return toResponse(roleRepository.save(role));
    }

    public void delete(Integer id) {
        findById(id);
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Suppression logique impossible: la table role ne contient pas de champ actif"
        );
    }

    private Role findById(Integer id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Role introuvable"));
    }

    private void ensureCodeUnique(String code, Integer currentId) {
        roleRepository.findByCode(code)
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Le code role existe deja");
                });
    }

    private RoleResponse toResponse(Role role) {
        List<String> permissions = role.getPermissions().stream()
                .filter(permission -> Boolean.TRUE.equals(permission.getActif()))
                .map(Permission::getCode)
                .toList();

        return new RoleResponse(role.getId(), role.getCode(), role.getLibelle(), permissions);
    }

    private String normalizeRequired(String value) {
        return value == null ? null : value.trim();
    }

    private Set<Permission> findPermissions(List<Integer> permissionIds) {
        if (permissionIds == null || permissionIds.isEmpty()) {
            return new HashSet<>();
        }

        List<Permission> permissions = permissionRepository.findAllById(permissionIds);

        if (permissions.size() != new HashSet<>(permissionIds).size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Permission introuvable");
        }

        return new HashSet<>(permissions);
    }
}
