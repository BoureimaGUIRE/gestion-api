package com.gestion.controller;

import com.gestion.dto.request.AchatCancelRequest;
import com.gestion.dto.request.AchatCreateRequest;
import com.gestion.dto.request.AchatUpdateRequest;
import com.gestion.dto.request.AchatValidateRequest;
import com.gestion.dto.response.AchatArticleDisponibleResponse;
import com.gestion.dto.response.AchatResponse;
import com.gestion.dto.response.PartenaireResponse;
import com.gestion.security.JwtService;
import com.gestion.service.AchatService;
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
@RequestMapping("/api/achats")
public class AchatController {

    private final AchatService achatService;
    private final JwtService jwtService;

    public AchatController(AchatService achatService, JwtService jwtService) {
        this.achatService = achatService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public List<AchatResponse> list(HttpServletRequest request) {
        return achatService.list(currentSuccursaleId(request));
    }

    @GetMapping("/articles")
    public List<AchatArticleDisponibleResponse> getArticles() {
        return achatService.getArticles();
    }

    @GetMapping("/fournisseurs")
    public List<PartenaireResponse> getFournisseurs() {
        return achatService.getFournisseurs();
    }

    @GetMapping("/{id}")
    public AchatResponse getById(@PathVariable Long id, HttpServletRequest request) {
        return achatService.getById(id, currentSuccursaleId(request));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AchatResponse create(@Valid @RequestBody AchatCreateRequest requestBody, HttpServletRequest request) {
        return achatService.create(requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    @PutMapping("/{id}")
    public AchatResponse updateBrouillon(@PathVariable Long id, @Valid @RequestBody AchatUpdateRequest requestBody, HttpServletRequest request) {
        return achatService.updateBrouillon(id, requestBody, currentSuccursaleId(request));
    }

    @PostMapping("/{id}/validate")
    public AchatResponse validate(@PathVariable Long id, @Valid @RequestBody AchatValidateRequest requestBody, HttpServletRequest request) {
        return achatService.validate(id, requestBody == null ? new AchatValidateRequest() : requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    @PostMapping("/{id}/cancel")
    public AchatResponse cancel(@PathVariable Long id, @RequestBody(required = false) AchatCancelRequest requestBody, HttpServletRequest request) {
        return achatService.cancel(id, requestBody == null ? new AchatCancelRequest() : requestBody, currentSuccursaleId(request));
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
