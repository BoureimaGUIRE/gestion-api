package com.gestion.controller;

import com.gestion.dto.response.StockReportPageResponse;
import com.gestion.security.JwtService;
import com.gestion.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;
    private final JwtService jwtService;

    public ReportController(ReportService reportService, JwtService jwtService) {
        this.reportService = reportService;
        this.jwtService = jwtService;
    }

    @GetMapping("/stock")
    public StockReportPageResponse getStockReport(@RequestParam(required = false) Long categorieId,
                                                  @RequestParam(required = false) String articleSearch,
                                                  @RequestParam(required = false) String statutStock,
                                                  @RequestParam(required = false, defaultValue = "false") boolean afficherAlertesSeulement,
                                                  HttpServletRequest request) {
        return reportService.getStockReport(currentSuccursaleId(request), categorieId, articleSearch, statutStock, afficherAlertesSeulement);
    }

    private Long currentSuccursaleId(HttpServletRequest request) {
        return jwtService.extractSuccursaleId(currentToken(request));
    }

    private String currentToken(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return "";
        }
        return authorizationHeader.substring(7);
    }
}
