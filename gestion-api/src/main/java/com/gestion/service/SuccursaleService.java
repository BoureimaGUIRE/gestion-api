package com.gestion.service;

import com.gestion.dto.request.SuccursaleCreateRequest;
import com.gestion.dto.request.SuccursaleUpdateRequest;
import com.gestion.dto.response.SuccursaleResponse;
import com.gestion.entity.Succursale;
import com.gestion.repository.SuccursaleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SuccursaleService {

    private final SuccursaleRepository succursaleRepository;
    private final CodeGeneratorService codeGeneratorService;

    public SuccursaleService(SuccursaleRepository succursaleRepository,
                             CodeGeneratorService codeGeneratorService) {
        this.succursaleRepository = succursaleRepository;
        this.codeGeneratorService = codeGeneratorService;
    }

    public List<SuccursaleResponse> getAll(boolean includeInactive) {
        List<Succursale> succursales = includeInactive
                ? succursaleRepository.findAll()
                : succursaleRepository.findByActifTrue();

        return succursales.stream()
                .map(this::toResponse)
                .toList();
    }

    public SuccursaleResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public SuccursaleResponse create(SuccursaleCreateRequest request) {
        String codeSuccursale = codeGeneratorService.generateCode("SUCCURSALE");
        ensureCodeUnique(codeSuccursale, null);

        Succursale succursale = new Succursale();
        succursale.setCodeSuccursale(codeSuccursale);
        succursale.setNom(normalize(request.getNom()));
        succursale.setQuartier(normalize(request.getQuartier()));
        succursale.setVille(normalize(request.getVille()));
        succursale.setTelephone(normalize(request.getTelephone()));
        succursale.setActif(true);

        return toResponse(succursaleRepository.save(succursale));
    }

    public SuccursaleResponse update(Long id, SuccursaleUpdateRequest request) {
        Succursale succursale = findById(id);
        String codeSuccursale = normalize(request.getCodeSuccursale());
        ensureCodeUnique(codeSuccursale, id);

        succursale.setCodeSuccursale(codeSuccursale);
        succursale.setNom(normalize(request.getNom()));
        succursale.setQuartier(normalize(request.getQuartier()));
        succursale.setVille(normalize(request.getVille()));
        succursale.setTelephone(normalize(request.getTelephone()));

        if (request.getActif() != null) {
            succursale.setActif(request.getActif());
        }

        return toResponse(succursaleRepository.save(succursale));
    }

    public void delete(Long id) {
        Succursale succursale = findById(id);
        succursale.setActif(false);
        succursaleRepository.save(succursale);
    }

    private Succursale findById(Long id) {
        return succursaleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Succursale introuvable"));
    }

    private void ensureCodeUnique(String codeSuccursale, Long currentId) {
        succursaleRepository.findByCodeSuccursale(codeSuccursale)
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Le code succursale existe deja");
                });
    }

    private SuccursaleResponse toResponse(Succursale succursale) {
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

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }
}
