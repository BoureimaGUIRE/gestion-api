package com.gestion.controller;

import com.gestion.dto.request.StockInitRequest;
import com.gestion.dto.request.StockUpdateRequest;
import com.gestion.dto.response.MouvementStockResponse;
import com.gestion.dto.response.StockAvailableArticleResponse;
import com.gestion.dto.response.StockResponse;
import com.gestion.security.JwtService;
import com.gestion.service.StockService;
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
@RequestMapping("/api/stocks")
public class StockController {

    private final StockService stockService;
    private final JwtService jwtService;

    public StockController(StockService stockService, JwtService jwtService) {
        this.stockService = stockService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public List<StockResponse> getAll(HttpServletRequest request) {
        return stockService.getAll(currentSuccursaleId(request));
    }

    @GetMapping("/low")
    public List<StockResponse> getLow(HttpServletRequest request) {
        return stockService.getLow(currentSuccursaleId(request));
    }

    @GetMapping("/mouvements")
    public List<MouvementStockResponse> getMouvements(HttpServletRequest request) {
        return stockService.getMouvements(currentSuccursaleId(request));
    }

    @GetMapping("/articles-disponibles")
    public List<StockAvailableArticleResponse> getArticlesDisponibles(HttpServletRequest request) {
        return stockService.getArticlesDisponibles(currentSuccursaleId(request));
    }

    @PostMapping("/init")
    @ResponseStatus(HttpStatus.CREATED)
    public StockResponse init(@Valid @RequestBody StockInitRequest requestBody, HttpServletRequest request) {
        return stockService.init(requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    @PutMapping("/{id}")
    public StockResponse update(
            @PathVariable Long id,
            @Valid @RequestBody StockUpdateRequest requestBody,
            HttpServletRequest request) {
        return stockService.update(id, requestBody, currentSuccursaleId(request), currentAgentId(request));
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
