package com.gestion.service;

import com.gestion.dto.request.AgentCreateRequest;
import com.gestion.dto.request.AgentUpdateRequest;
import com.gestion.dto.response.AgentResponse;
import com.gestion.entity.Agent;
import com.gestion.entity.Role;
import com.gestion.entity.Succursale;
import com.gestion.repository.AgentRepository;
import com.gestion.repository.RoleRepository;
import com.gestion.repository.SuccursaleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AgentService {

    private final AgentRepository agentRepository;
    private final RoleRepository roleRepository;
    private final SuccursaleRepository succursaleRepository;
    private final CodeGeneratorService codeGeneratorService;

    public AgentService(AgentRepository agentRepository,
                        RoleRepository roleRepository,
                        SuccursaleRepository succursaleRepository,
                        CodeGeneratorService codeGeneratorService) {
        this.agentRepository = agentRepository;
        this.roleRepository = roleRepository;
        this.succursaleRepository = succursaleRepository;
        this.codeGeneratorService = codeGeneratorService;
    }

    public List<AgentResponse> getAll(boolean includeInactive) {
        List<Agent> agents = includeInactive
                ? agentRepository.findAll()
                : agentRepository.findByActifTrue();

        return agents
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Optional<AgentResponse> getByLogin(String login) {
        return agentRepository.findByLogin(login)
                .map(this::toResponse);
    }

    public AgentResponse create(AgentCreateRequest request) {
        String codeAgent = codeGeneratorService.generateCode("AGENT");
        String login = normalizeRequired(request.getLogin());

        ensureCodeAgentUnique(codeAgent, null);
        ensureLoginUnique(login, null);

        Agent agent = new Agent();
        agent.setCodeAgent(codeAgent);
        agent.setNom(normalizeRequired(request.getNom()));
        agent.setPrenom(normalizeRequired(request.getPrenom()));
        agent.setLogin(login);
        agent.setPasswordHash(BCrypt.hashpw(request.getPassword(), BCrypt.gensalt()));
        agent.setRole(findRole(request.getRoleId()));
        agent.setSuccursale(findSuccursale(request.getSuccursaleId()));
        agent.setActif(true);
        agent.setCreatedAt(LocalDateTime.now());

        return toResponse(agentRepository.save(agent));
    }

    public AgentResponse update(Long id, AgentUpdateRequest request) {
        Agent agent = findById(id);
        String codeAgent = normalizeRequired(request.getCodeAgent());
        String login = normalizeRequired(request.getLogin());

        ensureCodeAgentUnique(codeAgent, id);
        ensureLoginUnique(login, id);

        agent.setCodeAgent(codeAgent);
        agent.setNom(normalizeRequired(request.getNom()));
        agent.setPrenom(normalizeRequired(request.getPrenom()));
        agent.setLogin(login);
        agent.setRole(findRole(request.getRoleId()));
        agent.setSuccursale(findSuccursale(request.getSuccursaleId()));
        agent.setUpdatedAt(LocalDateTime.now());

        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            agent.setPasswordHash(BCrypt.hashpw(request.getPassword(), BCrypt.gensalt()));
        }

        if (request.getActif() != null) {
            agent.setActif(request.getActif());
        }

        return toResponse(agentRepository.save(agent));
    }

    public void delete(Long id) {
        Agent agent = findById(id);
        agent.setActif(false);
        agent.setUpdatedAt(LocalDateTime.now());
        agentRepository.save(agent);
    }

    private Agent findById(Long id) {
        return agentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agent introuvable"));
    }

    private Role findRole(Integer roleId) {
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role introuvable"));
    }

    private Succursale findSuccursale(Long succursaleId) {
        if (succursaleId == null) {
            return null;
        }

        return succursaleRepository.findById(succursaleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Succursale introuvable"));
    }

    private void ensureCodeAgentUnique(String codeAgent, Long currentId) {
        agentRepository.findByCodeAgent(codeAgent)
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Le code agent existe deja");
                });
    }

    private void ensureLoginUnique(String login, Long currentId) {
        agentRepository.findByLogin(login)
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Le login existe deja");
                });
    }

    private AgentResponse toResponse(Agent agent) {
        AgentResponse response = new AgentResponse();
        response.setId(agent.getId());
        response.setCodeAgent(agent.getCodeAgent());
        response.setNom(agent.getNom());
        response.setPrenom(agent.getPrenom());
        response.setLogin(agent.getLogin());
        response.setActif(agent.getActif());
        response.setCreatedAt(agent.getCreatedAt());
        response.setUpdatedAt(agent.getUpdatedAt());
        response.setRoleId(agent.getRole().getId());
        response.setSuccursaleId(
                agent.getSuccursale() != null ? agent.getSuccursale().getId() : null
        );
        return response;
    }

    private String normalizeRequired(String value) {
        return value == null ? null : value.trim();
    }
}
