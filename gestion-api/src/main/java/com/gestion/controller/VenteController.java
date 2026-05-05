package com.gestion.controller;

import com.gestion.dto.request.VenteCancelRequest;
import com.gestion.dto.request.VenteCreateRequest;
import com.gestion.dto.request.VenteUpdateRequest;
import com.gestion.dto.request.VenteValidateRequest;
import com.gestion.dto.response.VenteArticleDisponibleResponse;
import com.gestion.dto.response.PartenaireResponse;
import com.gestion.dto.response.VenteResponse;
import com.gestion.security.JwtService;
import com.gestion.service.VenteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ventes")
public class VenteController {

    private final VenteService venteService;
    private final JwtService jwtService;

    public VenteController(VenteService venteService, JwtService jwtService) {
        this.venteService = venteService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public List<VenteResponse> list(HttpServletRequest request) {
        return venteService.list(currentSuccursaleId(request));
    }

    @GetMapping("/articles-disponibles")
    public List<VenteArticleDisponibleResponse> getArticlesDisponibles(HttpServletRequest request) {
        return venteService.getArticlesDisponibles(currentSuccursaleId(request));
    }

    @GetMapping("/clients")
    public List<PartenaireResponse> getClients() {
        return venteService.getClients();
    }

    @GetMapping("/{id}")
    public VenteResponse getById(@PathVariable Long id, HttpServletRequest request) {
        return venteService.getById(id, currentSuccursaleId(request));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VenteResponse create(@Valid @RequestBody VenteCreateRequest requestBody, HttpServletRequest request) {
        return venteService.create(requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    @PutMapping("/{id}")
    public VenteResponse updateBrouillon(@PathVariable Long id, @Valid @RequestBody VenteUpdateRequest requestBody, HttpServletRequest request) {
        return venteService.updateBrouillon(id, requestBody, currentSuccursaleId(request));
    }

    @PostMapping("/{id}/validate")
    public VenteResponse validate(@PathVariable Long id, @Valid @RequestBody VenteValidateRequest requestBody, HttpServletRequest request) {
        return venteService.validate(id, requestBody == null ? new VenteValidateRequest() : requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    @PostMapping("/{id}/cancel")
    public VenteResponse cancel(@PathVariable Long id, @RequestBody(required = false) VenteCancelRequest requestBody, HttpServletRequest request) {
        return venteService.cancel(id, requestBody == null ? new VenteCancelRequest() : requestBody, currentSuccursaleId(request));
    }

    private Long currentSuccursaleId(HttpServletRequest request) {
        return jwtService.extractSuccursaleId(currentToken(request));
    }

    private Long currentAgentId(HttpServletRequest request) {
        return jwtService.extractAgentId(currentToken(request));
    }

    private String currentToken(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) return "";
        return authorizationHeader.substring(7);
    }
}
