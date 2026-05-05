package com.gestion.service;

import com.gestion.dto.request.PartenaireCreateRequest;
import com.gestion.dto.request.PartenaireUpdateRequest;
import com.gestion.dto.response.PartenaireResponse;
import com.gestion.entity.Partenaire;
import com.gestion.repository.PartenaireRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class PartenaireService {

    private static final String CLIENT = "CLIENT";
    private static final String FOURNISSEUR = "FOURNISSEUR";

    private final PartenaireRepository partenaireRepository;
    private final CodeGeneratorService codeGeneratorService;
    private final JournalActiviteService journalActiviteService;

    public PartenaireService(PartenaireRepository partenaireRepository,
                             CodeGeneratorService codeGeneratorService,
                             JournalActiviteService journalActiviteService) {
        this.partenaireRepository = partenaireRepository;
        this.codeGeneratorService = codeGeneratorService;
        this.journalActiviteService = journalActiviteService;
    }

    public List<PartenaireResponse> getAll(String type, boolean includeInactifs) {
        String normalizedType = normalizeTypeOptional(type);
        List<Partenaire> partenaires;

        if (normalizedType == null) {
            partenaires = includeInactifs
                    ? partenaireRepository.findAllByOrderByNomAsc()
                    : partenaireRepository.findByActifTrueOrderByNomAsc();
        } else {
            partenaires = includeInactifs
                    ? partenaireRepository.findByTypePartenaireOrderByNomAsc(normalizedType)
                    : partenaireRepository.findByTypePartenaireAndActifTrueOrderByNomAsc(normalizedType);
        }

        return partenaires.stream().map(this::toResponse).toList();
    }

    public PartenaireResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public PartenaireResponse create(PartenaireCreateRequest request) {
        String typePartenaire = normalizeTypeRequired(request.getTypePartenaire());
        String codePartenaire = codeGeneratorService.generateCode(typePartenaire);
        ensureCodeUnique(codePartenaire, null);

        Partenaire partenaire = new Partenaire();
        partenaire.setCodePartenaire(codePartenaire);
        partenaire.setNom(normalizeRequired(request.getNom(), "Le nom est obligatoire"));
        partenaire.setTelephone1(normalizeRequired(request.getTelephone1(), "Le téléphone 1 est obligatoire"));
        partenaire.setTelephone2(normalizeOptional(request.getTelephone2()));
        partenaire.setEmail(normalizeOptional(request.getEmail()));
        partenaire.setIfu(normalizeOptional(request.getIfu()));
        partenaire.setRccm(normalizeOptional(request.getRccm()));
        partenaire.setAdresse(normalizeOptional(request.getAdresse()));
        partenaire.setTypePartenaire(typePartenaire);
        partenaire.setActif(true);

        Partenaire saved = partenaireRepository.save(partenaire);
        journalActiviteService.logSuccess(null, null, "PARTENAIRE", "PARTENAIRE_CREATE", "Partenaire", saved.getId(),
                "partenaire", saved.getId(), saved.getCodePartenaire(), "Création du partenaire " + saved.getCodePartenaire(),
                null, partenaireAuditData(saved), null);
        return toResponse(saved);
    }

    public PartenaireResponse update(Long id, PartenaireUpdateRequest request, boolean canUpdateActif) {
        Partenaire partenaire = findById(id);
        partenaire.setNom(normalizeRequired(request.getNom(), "Le nom est obligatoire"));
        partenaire.setTelephone1(normalizeRequired(request.getTelephone1(), "Le téléphone 1 est obligatoire"));
        partenaire.setTelephone2(normalizeOptional(request.getTelephone2()));
        partenaire.setEmail(normalizeOptional(request.getEmail()));
        partenaire.setIfu(normalizeOptional(request.getIfu()));
        partenaire.setRccm(normalizeOptional(request.getRccm()));
        partenaire.setAdresse(normalizeOptional(request.getAdresse()));
        partenaire.setTypePartenaire(normalizeTypeRequired(request.getTypePartenaire()));

        if (canUpdateActif && request.getActif() != null) {
            partenaire.setActif(request.getActif());
        }

        Partenaire saved = partenaireRepository.save(partenaire);
        journalActiviteService.logSuccess(null, null, "PARTENAIRE", "PARTENAIRE_UPDATE", "Partenaire", saved.getId(),
                "partenaire", saved.getId(), saved.getCodePartenaire(), "Mise à jour du partenaire " + saved.getCodePartenaire(),
                null, partenaireAuditData(saved), null);
        return toResponse(saved);
    }

    public void delete(Long id) {
        Partenaire partenaire = findById(id);
        partenaire.setActif(false);
        Partenaire saved = partenaireRepository.save(partenaire);
        journalActiviteService.logSuccess(null, null, "PARTENAIRE", "PARTENAIRE_DELETE", "Partenaire", saved.getId(),
                "partenaire", saved.getId(), saved.getCodePartenaire(), "Suppression logique du partenaire " + saved.getCodePartenaire(),
                partenaireAuditData(saved), null, null);
    }

    public PartenaireResponse restore(Long id) {
        Partenaire partenaire = findById(id);
        partenaire.setActif(true);
        return toResponse(partenaireRepository.save(partenaire));
    }

    private Map<String, Object> partenaireAuditData(Partenaire partenaire) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("codePartenaire", partenaire.getCodePartenaire());
        data.put("nom", partenaire.getNom());
        data.put("typePartenaire", partenaire.getTypePartenaire());
        data.put("telephone1", partenaire.getTelephone1());
        data.put("email", partenaire.getEmail());
        data.put("actif", partenaire.getActif());
        return data;
    }

    private Partenaire findById(Long id) {
        return partenaireRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Partenaire introuvable"));
    }

    private void ensureCodeUnique(String codePartenaire, Long currentId) {
        partenaireRepository.findByCodePartenaire(codePartenaire)
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Le code partenaire existe déjà");
                });
    }

    private String normalizeTypeRequired(String value) {
        String type = normalizeTypeOptional(value);
        if (type == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le type partenaire est obligatoire");
        }
        return type;
    }

    private String normalizeTypeOptional(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        String type = value.trim().toUpperCase(Locale.ROOT);
        if (!CLIENT.equals(type) && !FOURNISSEUR.equals(type)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type partenaire invalide");
        }
        return type;
    }

    private String normalizeRequired(String value, String message) {
        String normalized = normalizeOptional(value);
        if (normalized == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return normalized;
    }

    private String normalizeOptional(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private PartenaireResponse toResponse(Partenaire partenaire) {
        PartenaireResponse response = new PartenaireResponse();
        response.setId(partenaire.getId());
        response.setCodePartenaire(partenaire.getCodePartenaire());
        response.setNom(partenaire.getNom());
        response.setTelephone1(partenaire.getTelephone1());
        response.setTelephone2(partenaire.getTelephone2());
        response.setEmail(partenaire.getEmail());
        response.setIfu(partenaire.getIfu());
        response.setRccm(partenaire.getRccm());
        response.setAdresse(partenaire.getAdresse());
        response.setTypePartenaire(partenaire.getTypePartenaire());
        response.setTypePartenaireLibelle(formatType(partenaire.getTypePartenaire()));
        response.setActif(partenaire.getActif());
        response.setCreatedAt(partenaire.getCreatedAt());
        response.setUpdatedAt(partenaire.getUpdatedAt());
        return response;
    }

    private String formatType(String typePartenaire) {
        if (CLIENT.equals(typePartenaire)) {
            return "Client";
        }
        if (FOURNISSEUR.equals(typePartenaire)) {
            return "Fournisseur";
        }
        return typePartenaire;
    }
}
