package com.gestion.service;

import com.gestion.dto.request.LoginRequest;
import com.gestion.dto.response.LoginResponse;
import com.gestion.dto.response.PreLoginResponse;
import com.gestion.dto.response.SuccursaleResponse;
import com.gestion.entity.Agent;
import com.gestion.entity.Permission;
import com.gestion.entity.Role;
import com.gestion.entity.Succursale;
import com.gestion.repository.AgentRepository;
import com.gestion.repository.SuccursaleRepository;
import com.gestion.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;

@Service
public class AuthService {

    private final AgentRepository agentRepository;
    private final SuccursaleRepository succursaleRepository;
    private final JwtService jwtService;

    public AuthService(AgentRepository agentRepository,
                       SuccursaleRepository succursaleRepository,
                       JwtService jwtService) {
        this.agentRepository = agentRepository;
        this.succursaleRepository = succursaleRepository;
        this.jwtService = jwtService;
    }

    public PreLoginResponse preLogin(LoginRequest request) {
        Agent agent = authenticate(request);
        Role role = requireRole(agent);
        List<SuccursaleResponse> succursalesActives = succursaleRepository.findByActifTrue().stream()
                .map(this::toSuccursaleResponse)
                .toList();

        return new PreLoginResponse(
                agent.getId(),
                agent.getCodeAgent(),
                agent.getLogin(),
                agent.getNom(),
                agent.getPrenom(),
                role.getCode(),
                succursalesActives
        );
    }

    public LoginResponse login(LoginRequest request) {
        Agent agent = authenticate(request);
        Role role = requireRole(agent);
        Succursale succursale = requireActiveSuccursale(request.getSuccursaleId());

        String token = jwtService.generateToken(agent, succursale);
        List<String> permissions = (role.getPermissions() == null ? Collections.<Permission>emptySet() : role.getPermissions()).stream()
                .filter(permission -> Boolean.TRUE.equals(permission.getActif()))
                .map(permission -> permission.getCode())
                .toList();

        return new LoginResponse(
                agent.getId(),
                agent.getCodeAgent(),
                agent.getLogin(),
                agent.getNom(),
                agent.getPrenom(),
                role.getId(),
                role.getCode(),
                role.getLibelle(),
                succursale.getId(),
                succursale.getCodeSuccursale(),
                succursale.getNom(),
                agent.getActif(),
                permissions,
                "Bearer",
                token,
                jwtService.getExpirationMillis(),
                "Connexion reussie"
        );
    }

    private Agent authenticate(LoginRequest request) {
        Agent agent = agentRepository.findByLogin(request.getLogin())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login incorrect"));

        boolean passwordOk = BCrypt.checkpw(request.getPassword(), agent.getPasswordHash());

        if (!passwordOk) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login incorrect");
        }

        if (!Boolean.TRUE.equals(agent.getActif())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Compte desactive");
        }

        return agent;
    }

    private Role requireRole(Agent agent) {
        Role role = agent.getRole();
        if (role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Role manquant pour ce compte");
        }

        return role;
    }

    private Succursale requireActiveSuccursale(Long succursaleId) {
        if (succursaleId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Succursale obligatoire");
        }

        Succursale succursale = succursaleRepository.findById(succursaleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Succursale introuvable"));

        if (!Boolean.TRUE.equals(succursale.getActif())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Succursale inactive");
        }

        return succursale;
    }

    private SuccursaleResponse toSuccursaleResponse(Succursale succursale) {
        SuccursaleResponse response = new SuccursaleResponse();
        response.setId(succursale.getId());
        response.setCodeSuccursale(succursale.getCodeSuccursale());
        response.setNom(succursale.getNom());
        response.setQuartier(succursale.getQuartier());
        response.setVille(succursale.getVille());
        response.setTelephone(succursale.getTelephone());
        response.setActif(succursale.getActif());
        response.setVersion(succursale.getVersion());
        return response;
    }
}
