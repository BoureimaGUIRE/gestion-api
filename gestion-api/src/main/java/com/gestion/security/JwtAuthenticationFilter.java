package com.gestion.security;

import com.gestion.entity.Agent;
import com.gestion.entity.Permission;
import com.gestion.repository.AgentRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AgentRepository agentRepository;

    public JwtAuthenticationFilter(JwtService jwtService, AgentRepository agentRepository) {
        this.jwtService = jwtService;
        this.agentRepository = agentRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7);

        if (!jwtService.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        String login = jwtService.extractLogin(token);

        if (login != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            agentRepository.findByLogin(login)
                    .filter(agent -> Boolean.TRUE.equals(agent.getActif()))
                    .ifPresent(agent -> authenticate(request, agent));
        }

        filterChain.doFilter(request, response);
    }

    private void authenticate(HttpServletRequest request, Agent agent) {
        if (agent.getRole() == null) {
            return;
        }

        String roleCode = agent.getRole().getCode();
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + roleCode));

        (agent.getRole().getPermissions() == null ? Collections.<Permission>emptySet() : agent.getRole().getPermissions()).stream()
                .filter(permission -> Boolean.TRUE.equals(permission.getActif()))
                .map(permission -> new SimpleGrantedAuthority(permission.getCode()))
                .forEach(authorities::add);

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                agent.getLogin(),
                null,
                authorities
        );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
