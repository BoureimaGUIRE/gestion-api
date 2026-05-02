package com.gestion.controller;

import com.gestion.dto.request.SuccursaleCreateRequest;
import com.gestion.dto.request.SuccursaleUpdateRequest;
import com.gestion.dto.response.SuccursaleResponse;
import com.gestion.service.SuccursaleService;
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
@RequestMapping("/api/succursales")
public class SuccursaleController {

    private final SuccursaleService succursaleService;

    public SuccursaleController(SuccursaleService succursaleService) {
        this.succursaleService = succursaleService;
    }

    @GetMapping
    public List<SuccursaleResponse> getAll(
            @RequestParam(defaultValue = "false") boolean includeInactive,
            Authentication authentication) {
        return succursaleService.getAll(canIncludeInactive(includeInactive, authentication));
    }

    @GetMapping("/{id}")
    public SuccursaleResponse getById(@PathVariable Long id) {
        return succursaleService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SuccursaleResponse create(@Valid @RequestBody SuccursaleCreateRequest request) {
        return succursaleService.create(request);
    }

    @PutMapping("/{id}")
    public SuccursaleResponse update(
            @PathVariable Long id,
            @Valid @RequestBody SuccursaleUpdateRequest request) {
        return succursaleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        succursaleService.delete(id);
    }

    private boolean canIncludeInactive(boolean includeInactive, Authentication authentication) {
        return includeInactive && authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
