package com.gestion.controller;

import com.gestion.dto.request.ReglementCreateRequest;
import com.gestion.dto.response.OperationFinanciereResponse;
import com.gestion.dto.response.ReglementResponse;
import com.gestion.security.JwtService;
import com.gestion.service.ReglementService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reglements")
public class ReglementController {

    private final ReglementService reglementService;
    private final JwtService jwtService;

    public ReglementController(ReglementService reglementService, JwtService jwtService) {
        this.reglementService = reglementService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public List<ReglementResponse> listReglements(HttpServletRequest request) {
        return reglementService.listReglements(currentSuccursaleId(request));
    }

    @GetMapping("/operations-en-cours")
    public List<OperationFinanciereResponse> listOperationsEnCours(HttpServletRequest request) {
        return reglementService.listOperationsEnCours(currentSuccursaleId(request));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReglementResponse create(@Valid @RequestBody ReglementCreateRequest requestBody, HttpServletRequest request) {
        return reglementService.createReglement(requestBody, currentSuccursaleId(request), currentAgentId(request));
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
