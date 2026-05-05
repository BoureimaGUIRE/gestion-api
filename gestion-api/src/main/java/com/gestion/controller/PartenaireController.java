package com.gestion.controller;

import com.gestion.dto.request.PartenaireCreateRequest;
import com.gestion.dto.request.PartenaireUpdateRequest;
import com.gestion.dto.response.PartenaireResponse;
import com.gestion.service.PartenaireService;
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
@RequestMapping("/api/partenaires")
public class PartenaireController {

    private final PartenaireService partenaireService;

    public PartenaireController(PartenaireService partenaireService) {
        this.partenaireService = partenaireService;
    }

    @GetMapping
    public List<PartenaireResponse> getAll(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "false") boolean includeInactifs,
            Authentication authentication) {
        return partenaireService.getAll(type, canIncludeInactive(includeInactifs, authentication));
    }

    @GetMapping("/{id}")
    public PartenaireResponse getById(@PathVariable Long id) {
        return partenaireService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartenaireResponse create(@Valid @RequestBody PartenaireCreateRequest request) {
        return partenaireService.create(request);
    }

    @PutMapping("/{id}")
    public PartenaireResponse update(
            @PathVariable Long id,
            @Valid @RequestBody PartenaireUpdateRequest request,
            Authentication authentication) {
        return partenaireService.update(id, request, isAdmin(authentication));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        partenaireService.delete(id);
    }

    @PutMapping("/{id}/restore")
    public PartenaireResponse restore(@PathVariable Long id) {
        return partenaireService.restore(id);
    }

    private boolean canIncludeInactive(boolean includeInactifs, Authentication authentication) {
        return includeInactifs && isAdmin(authentication);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
