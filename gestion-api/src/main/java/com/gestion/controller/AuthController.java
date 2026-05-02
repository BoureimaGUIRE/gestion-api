package com.gestion.controller;

import com.gestion.dto.request.LoginRequest;
import com.gestion.dto.response.LoginResponse;
import com.gestion.dto.response.PreLoginResponse;
import com.gestion.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/pre-login")
    public PreLoginResponse preLogin(@RequestBody LoginRequest request) {
        return authService.preLogin(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
