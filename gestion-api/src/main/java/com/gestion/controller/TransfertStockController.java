package com.gestion.controller;

import com.gestion.dto.request.TransfertStockRequest;
import com.gestion.dto.response.StockResponse;
import com.gestion.dto.response.SuccursaleResponse;
import com.gestion.dto.response.TransfertStockResponse;
import com.gestion.security.JwtService;
import com.gestion.service.StockService;
import com.gestion.service.SuccursaleService;
import com.gestion.service.TransfertStockService;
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
@RequestMapping("/api/transferts")
public class TransfertStockController {

    private final TransfertStockService transfertStockService;
    private final StockService stockService;
    private final SuccursaleService succursaleService;
    private final JwtService jwtService;

    public TransfertStockController(TransfertStockService transfertStockService,
                                    StockService stockService,
                                    SuccursaleService succursaleService,
                                    JwtService jwtService) {
        this.transfertStockService = transfertStockService;
        this.stockService = stockService;
        this.succursaleService = succursaleService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public List<TransfertStockResponse> list(HttpServletRequest request) {
        return transfertStockService.list(currentSuccursaleId(request));
    }

    @GetMapping("/stocks-source")
    public List<StockResponse> getStocksSource(HttpServletRequest request) {
        return stockService.getAll(currentSuccursaleId(request));
    }

    @GetMapping("/succursales-destination")
    public List<SuccursaleResponse> getSuccursalesDestination() {
        return succursaleService.getAll(false);
    }

    @GetMapping("/{id}")
    public TransfertStockResponse getById(@PathVariable Long id, HttpServletRequest request) {
        return transfertStockService.getById(id, currentSuccursaleId(request));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransfertStockResponse create(@Valid @RequestBody TransfertStockRequest requestBody, HttpServletRequest request) {
        return transfertStockService.create(requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    @PutMapping("/{id}")
    public TransfertStockResponse updateBrouillon(@PathVariable Long id, @Valid @RequestBody TransfertStockRequest requestBody, HttpServletRequest request) {
        return transfertStockService.updateBrouillon(id, requestBody, currentSuccursaleId(request));
    }

    @PostMapping("/{id}/validate")
    public TransfertStockResponse validate(@PathVariable Long id, HttpServletRequest request) {
        return transfertStockService.validate(id, currentSuccursaleId(request), currentAgentId(request));
    }

    @PostMapping("/{id}/cancel")
    public TransfertStockResponse cancel(@PathVariable Long id, HttpServletRequest request) {
        return transfertStockService.cancel(id, currentSuccursaleId(request));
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
