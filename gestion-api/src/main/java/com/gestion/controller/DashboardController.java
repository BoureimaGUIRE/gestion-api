package com.gestion.controller;

import com.gestion.dto.response.DashboardResponse;
import com.gestion.security.JwtService;
import com.gestion.service.DashboardService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final JwtService jwtService;

    public DashboardController(DashboardService dashboardService, JwtService jwtService) {
        this.dashboardService = dashboardService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public DashboardResponse getDashboard(HttpServletRequest request) {
        return dashboardService.getDashboard(currentSuccursaleId(request));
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
