package com.gestion.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.dto.response.JournalActiviteDetailResponse;
import com.gestion.dto.response.JournalActiviteResponse;
import com.gestion.entity.Agent;
import com.gestion.entity.JournalActivite;
import com.gestion.entity.Succursale;
import com.gestion.repository.AgentRepository;
import com.gestion.repository.JournalActiviteRepository;
import com.gestion.repository.SuccursaleRepository;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class JournalActiviteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(JournalActiviteService.class);

    private final JournalActiviteRepository journalActiviteRepository;
    private final AgentRepository agentRepository;
    private final SuccursaleRepository succursaleRepository;
    private final ObjectMapper objectMapper;

    public JournalActiviteService(JournalActiviteRepository journalActiviteRepository,
                                  AgentRepository agentRepository,
                                  SuccursaleRepository succursaleRepository,
                                  ObjectMapper objectMapper) {
        this.journalActiviteRepository = journalActiviteRepository;
        this.agentRepository = agentRepository;
        this.succursaleRepository = succursaleRepository;
        this.objectMapper = objectMapper;
    }

    public void logSuccess(Long agentId,
                           Long succursaleId,
                           String module,
                           String action,
                           String entity,
                           Long entityId,
                           String tableCible,
                           Long cibleId,
                           String referenceCible,
                           String description,
                           Object ancienneValeur,
                           Object nouvelleValeur,
                           Object data) {
        logAction(agentId, succursaleId, module, action, entity, entityId, tableCible, cibleId, referenceCible,
                description, ancienneValeur, nouvelleValeur, data, "SUCCES", "INFO");
    }

    public void logError(Long agentId,
                         Long succursaleId,
                         String module,
                         String action,
                         String entity,
                         Long entityId,
                         String tableCible,
                         Long cibleId,
                         String referenceCible,
                         String description,
                         Object data) {
        logAction(agentId, succursaleId, module, action, entity, entityId, tableCible, cibleId, referenceCible,
                description, null, null, data, "ECHEC", "ERROR");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAction(Long agentId,
                          Long succursaleId,
                          String module,
                          String action,
                          String entity,
                          Long entityId,
                          String tableCible,
                          Long cibleId,
                          String referenceCible,
                          String description,
                          Object ancienneValeur,
                          Object nouvelleValeur,
                          Object data,
                          String statut,
                          String niveau) {
        try {
            Optional<Agent> agent = resolveAgent(agentId);
            Optional<Succursale> succursale = succursaleId == null ? Optional.empty() : succursaleRepository.findById(succursaleId);

            JournalActivite journal = new JournalActivite();
            agent.ifPresent(journal::setAgent);
            succursale.ifPresent(journal::setSuccursale);
            journal.setAction(action);
            journal.setDateAction(LocalDateTime.now());
            journal.setNomUtilisateur(agent.map(this::buildAgentName).orElse(null));
            journal.setRoleId(agent.map(Agent::getRole).filter(role -> role.getId() != null).map(role -> role.getId().longValue()).orElse(null));
            journal.setModule(normalizeCode(module, "GENERAL"));
            journal.setEntity(entity);
            journal.setEntityId(entityId);
            journal.setTableCible(tableCible);
            journal.setCibleId(cibleId);
            journal.setReferenceCible(referenceCible);
            journal.setDescription(description);
            journal.setAncienneValeur(toJson(ancienneValeur));
            journal.setNouvelleValeur(toJson(nouvelleValeur));
            journal.setData(toJson(data));
            journal.setStatut(normalizeCode(statut, "SUCCES"));
            journal.setNiveau(normalizeCode(niveau, "INFO"));

            journalActiviteRepository.save(journal);
        } catch (Exception exception) {
            LOGGER.warn("Impossible d'enregistrer le journal d'activite pour l'action {}", action, exception);
        }
    }

    @Transactional(readOnly = true)
    public Page<JournalActiviteResponse> search(String dateDebut,
                                                String dateFin,
                                                String module,
                                                String action,
                                                Long agentId,
                                                Long succursaleId,
                                                String statut,
                                                String niveau,
                                                String referenceCible,
                                                Pageable pageable) {
        if (!hasAnyFilter(dateDebut, dateFin, module, action, agentId, succursaleId, statut, niveau, referenceCible)) {
            return journalActiviteRepository.findAll(pageable).map(this::toResponse);
        }

        LocalDate parsedDateDebut = parseDate(dateDebut, "Date début invalide");
        LocalDate parsedDateFin = parseDate(dateFin, "Date fin invalide");

        return journalActiviteRepository.findAll(buildSpecification(parsedDateDebut, parsedDateFin, module, action, agentId,
                        succursaleId, statut, niveau, referenceCible), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public JournalActiviteDetailResponse getById(Long id) {
        JournalActivite journal = journalActiviteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Activité introuvable"));
        return toDetailResponse(journal);
    }

    @Transactional(readOnly = true)
    public List<String> getModules() {
        return journalActiviteRepository.findDistinctModules();
    }

    @Transactional(readOnly = true)
    public List<String> getActions() {
        return journalActiviteRepository.findDistinctActions();
    }

    private Specification<JournalActivite> buildSpecification(LocalDate dateDebut,
                                                              LocalDate dateFin,
                                                              String module,
                                                              String action,
                                                              Long agentId,
                                                              Long succursaleId,
                                                              String statut,
                                                              String niveau,
                                                              String referenceCible) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (dateDebut != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("dateAction"), dateDebut.atStartOfDay()));
            }
            if (dateFin != null) {
                predicates.add(builder.lessThan(root.get("dateAction"), dateFin.plusDays(1).atStartOfDay()));
            }
            if (hasText(module)) {
                predicates.add(builder.equal(root.get("module"), normalizeCode(module, null)));
            }
            if (hasText(action)) {
                predicates.add(builder.equal(root.get("action"), normalizeCode(action, null)));
            }
            if (agentId != null) {
                predicates.add(builder.equal(root.get("agent").get("id"), agentId));
            }
            if (succursaleId != null) {
                predicates.add(builder.equal(root.get("succursale").get("id"), succursaleId));
            }
            if (hasText(statut)) {
                predicates.add(builder.equal(root.get("statut"), normalizeCode(statut, null)));
            }
            if (hasText(niveau)) {
                predicates.add(builder.equal(root.get("niveau"), normalizeCode(niveau, null)));
            }
            if (hasText(referenceCible)) {
                predicates.add(builder.like(builder.lower(root.get("referenceCible")), "%" + referenceCible.toLowerCase(Locale.ROOT).trim() + "%"));
            }

            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private JournalActiviteDetailResponse toDetailResponse(JournalActivite journal) {
        JournalActiviteDetailResponse response = new JournalActiviteDetailResponse();
        fillBaseResponse(response, journal);
        response.setAncienneValeur(journal.getAncienneValeur());
        response.setNouvelleValeur(journal.getNouvelleValeur());
        response.setData(journal.getData());
        response.setAdresseIp(journal.getAdresseIp());
        response.setUserAgent(journal.getUserAgent());
        response.setSessionId(journal.getSessionId());
        return response;
    }

    private JournalActiviteResponse toResponse(JournalActivite journal) {
        JournalActiviteResponse response = new JournalActiviteResponse();
        fillBaseResponse(response, journal);
        return response;
    }

    private void fillBaseResponse(JournalActiviteResponse response, JournalActivite journal) {
        response.setId(journal.getId());
        response.setDateAction(journal.getDateAction());
        response.setAgentId(journal.getAgent() == null ? null : journal.getAgent().getId());
        response.setNomUtilisateur(journal.getNomUtilisateur());
        response.setSuccursaleId(journal.getSuccursale() == null ? null : journal.getSuccursale().getId());
        response.setSuccursaleNom(journal.getSuccursale() == null ? null : journal.getSuccursale().getNom());
        response.setModule(journal.getModule());
        response.setAction(journal.getAction());
        response.setEntity(journal.getEntity());
        response.setEntityId(journal.getEntityId());
        response.setTableCible(journal.getTableCible());
        response.setCibleId(journal.getCibleId());
        response.setReferenceCible(journal.getReferenceCible());
        response.setDescription(journal.getDescription());
        response.setStatut(journal.getStatut());
        response.setNiveau(journal.getNiveau());
    }

    private String buildAgentName(Agent agent) {
        String prenom = agent.getPrenom() == null ? "" : agent.getPrenom().trim();
        String nom = agent.getNom() == null ? "" : agent.getNom().trim();
        String fullName = (prenom + " " + nom).trim();
        return fullName.isBlank() ? agent.getLogin() : fullName;
    }

    private Optional<Agent> resolveAgent(Long agentId) {
        if (agentId != null) {
            return agentRepository.findById(agentId);
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return Optional.empty();
        }

        String login = authentication.getName();
        if ("anonymousUser".equals(login)) {
            return Optional.empty();
        }

        return agentRepository.findByLogin(login);
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(sanitize(value));
        } catch (JsonProcessingException exception) {
            try {
                return objectMapper.writeValueAsString(Map.of("erreur", "Conversion JSON impossible"));
            } catch (JsonProcessingException ignored) {
                return "{\"erreur\":\"Conversion JSON impossible\"}";
            }
        }
    }

    private Object sanitize(Object value) {
        if (!(value instanceof Map<?, ?> input)) {
            return value;
        }

        Map<String, Object> sanitized = new LinkedHashMap<>();
        input.forEach((key, mapValue) -> {
            String textKey = String.valueOf(key);
            if (!isSensitiveKey(textKey)) {
                sanitized.put(textKey, sanitize(mapValue));
            }
        });
        return sanitized;
    }

    private boolean isSensitiveKey(String key) {
        String lowerKey = key.toLowerCase(Locale.ROOT);
        return lowerKey.contains("password")
                || lowerKey.contains("motdepasse")
                || lowerKey.contains("mot_de_passe")
                || lowerKey.contains("token")
                || lowerKey.contains("passwordhash")
                || lowerKey.contains("password_hash");
    }

    private String normalizeCode(String value, String defaultValue) {
        if (!hasText(value)) {
            return defaultValue;
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private boolean hasAnyFilter(String dateDebut,
                                 String dateFin,
                                 String module,
                                 String action,
                                 Long agentId,
                                 Long succursaleId,
                                 String statut,
                                 String niveau,
                                 String referenceCible) {
        return hasText(dateDebut)
                || hasText(dateFin)
                || hasText(module)
                || hasText(action)
                || agentId != null
                || succursaleId != null
                || hasText(statut)
                || hasText(niveau)
                || hasText(referenceCible);
    }

    private LocalDate parseDate(String value, String message) {
        if (!hasText(value)) {
            return null;
        }

        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }
}
