package com.gestion.controller;

import com.gestion.dto.request.PrixArticleClotureRequest;
import com.gestion.dto.request.PrixArticleCreateRequest;
import com.gestion.dto.response.PrixArticleResponse;
import com.gestion.dto.response.StockAvailableArticleResponse;
import com.gestion.security.JwtService;
import com.gestion.service.PrixArticleService;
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
@RequestMapping("/api/prix")
public class PrixArticleController {

    private final PrixArticleService prixArticleService;
    private final JwtService jwtService;

    public PrixArticleController(PrixArticleService prixArticleService, JwtService jwtService) {
        this.prixArticleService = prixArticleService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public List<PrixArticleResponse> getAll(
            @RequestParam(defaultValue = "false") boolean includeHistorique,
            HttpServletRequest request) {
        return prixArticleService.getAll(currentSuccursaleId(request), includeHistorique);
    }

    @GetMapping("/article/{articleId}")
    public List<PrixArticleResponse> getHistoriqueArticle(@PathVariable Long articleId, HttpServletRequest request) {
        return prixArticleService.getHistoriqueArticle(articleId, currentSuccursaleId(request));
    }

    @GetMapping("/articles")
    public List<StockAvailableArticleResponse> getArticles() {
        return prixArticleService.getArticlesActifs();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrixArticleResponse create(@Valid @RequestBody PrixArticleCreateRequest requestBody, HttpServletRequest request) {
        return prixArticleService.create(requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    @PutMapping("/{id}/cloturer")
    public PrixArticleResponse cloturer(
            @PathVariable Long id,
            @Valid @RequestBody PrixArticleClotureRequest requestBody,
            HttpServletRequest request) {
        return prixArticleService.cloturer(id, requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    private Long currentSuccursaleId(HttpServletRequest request) {
        return jwtService.extractSuccursaleId(currentToken(request));
    }

    private Long currentAgentId(HttpServletRequest request) {
        return jwtService.extractAgentId(currentToken(request));
    }

    private String currentToken(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return "";
        }

        return authorizationHeader.substring(7);
    }
}
