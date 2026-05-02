package com.gestion.controller;

import com.gestion.dto.request.CategorieCreateRequest;
import com.gestion.dto.request.CategorieUpdateRequest;
import com.gestion.dto.response.CategorieResponse;
import com.gestion.service.CategorieService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategorieController {

    private final CategorieService categorieService;

    public CategorieController(CategorieService categorieService) {
        this.categorieService = categorieService;
    }

    @GetMapping
    public List<CategorieResponse> getAll(
            @RequestParam(defaultValue = "false") boolean includeInactive,
            Authentication authentication) {
        return categorieService.getAll(canIncludeInactive(includeInactive, authentication));
    }

    @GetMapping("/{id}")
    public CategorieResponse getById(@PathVariable Integer id) {
        return categorieService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategorieResponse create(@Valid @RequestBody CategorieCreateRequest request) {
        return categorieService.create(request);
    }

    @PutMapping("/{id}")
    public CategorieResponse update(
            @PathVariable Integer id,
            @Valid @RequestBody CategorieUpdateRequest request) {
        return categorieService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        categorieService.delete(id);
    }

    private boolean canIncludeInactive(boolean includeInactive, Authentication authentication) {
        return includeInactive && authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
