package com.gestion.controller;

import com.gestion.dto.request.InventaireCorrectionCreateRequest;
import com.gestion.dto.request.InventaireCorrectionTraiterRequest;
import com.gestion.dto.response.InventaireCorrectionResponse;
import com.gestion.security.JwtService;
import com.gestion.service.InventaireCorrectionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/inventaire-corrections")
public class InventaireCorrectionController {
    private final InventaireCorrectionService correctionService;
    private final JwtService jwtService;

    public InventaireCorrectionController(InventaireCorrectionService correctionService, JwtService jwtService) {
        this.correctionService = correctionService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public List<InventaireCorrectionResponse> getAll(@RequestParam(required = false) String statut, HttpServletRequest request) {
        return correctionService.getAll(currentSuccursaleId(request), statut);
    }

    @GetMapping("/{id}")
    public InventaireCorrectionResponse getById(@PathVariable Long id, HttpServletRequest request) {
        return correctionService.getById(id, currentSuccursaleId(request));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventaireCorrectionResponse create(@Valid @RequestBody InventaireCorrectionCreateRequest requestBody, HttpServletRequest request) {
        return correctionService.create(requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    @PutMapping("/{id}/valider")
    public InventaireCorrectionResponse valider(@PathVariable Long id, @RequestBody InventaireCorrectionTraiterRequest requestBody, HttpServletRequest request) {
        return correctionService.valider(id, requestBody == null ? new InventaireCorrectionTraiterRequest() : requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    @PutMapping("/{id}/rejeter")
    public InventaireCorrectionResponse rejeter(@PathVariable Long id, @RequestBody InventaireCorrectionTraiterRequest requestBody, HttpServletRequest request) {
        return correctionService.rejeter(id, requestBody == null ? new InventaireCorrectionTraiterRequest() : requestBody, currentSuccursaleId(request), currentAgentId(request));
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
