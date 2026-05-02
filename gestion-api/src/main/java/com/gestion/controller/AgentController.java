package com.gestion.controller;

import com.gestion.dto.request.AgentCreateRequest;
import com.gestion.dto.request.AgentUpdateRequest;
import com.gestion.dto.response.AgentResponse;
import com.gestion.service.AgentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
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
import java.util.Optional;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @GetMapping
    public List<AgentResponse> getAll(
            @RequestParam(defaultValue = "false") boolean includeInactive,
            Authentication authentication) {
        return agentService.getAll(canIncludeInactive(includeInactive, authentication));
    }

    @GetMapping("/by-login")
    public Optional<AgentResponse> getByLogin(@RequestParam String login) {
        return agentService.getByLogin(login);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgentResponse create(@Valid @RequestBody AgentCreateRequest request) {
        return agentService.create(request);
    }

    @PutMapping("/{id}")
    public AgentResponse update(
            @PathVariable Long id,
            @Valid @RequestBody AgentUpdateRequest request) {
        return agentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        agentService.delete(id);
    }

    private boolean canIncludeInactive(boolean includeInactive, Authentication authentication) {
        return includeInactive && authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
