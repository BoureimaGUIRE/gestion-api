package com.gestion.service;

import com.gestion.dto.request.CategorieCreateRequest;
import com.gestion.dto.request.CategorieUpdateRequest;
import com.gestion.dto.response.CategorieResponse;
import com.gestion.entity.Categorie;
import com.gestion.repository.CategorieRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategorieService {

    private final CategorieRepository categorieRepository;
    private final CodeGeneratorService codeGeneratorService;

    public CategorieService(CategorieRepository categorieRepository,
                            CodeGeneratorService codeGeneratorService) {
        this.categorieRepository = categorieRepository;
        this.codeGeneratorService = codeGeneratorService;
    }

    public List<CategorieResponse> getAll(boolean includeInactive) {
        List<Categorie> categories = includeInactive
                ? categorieRepository.findAll()
                : categorieRepository.findByActifTrue();

        return categories.stream()
                .map(this::toResponse)
                .toList();
    }

    public CategorieResponse getById(Integer id) {
        return toResponse(findById(id));
    }

    public CategorieResponse create(CategorieCreateRequest request) {
        String code = codeGeneratorService.generateCode("CATEGORIE");
        ensureCodeUnique(code, null);

        Categorie categorie = new Categorie();
        categorie.setCode(code);
        categorie.setLibelle(normalizeRequired(request.getLibelle()));
        categorie.setActif(true);

        return toResponse(categorieRepository.save(categorie));
    }

    public CategorieResponse update(Integer id, CategorieUpdateRequest request) {
        Categorie categorie = findById(id);
        String code = normalizeRequired(request.getCode());
        ensureCodeUnique(code, id);

        categorie.setCode(code);
        categorie.setLibelle(normalizeRequired(request.getLibelle()));

        if (request.getActif() != null) {
            categorie.setActif(request.getActif());
        }

        return toResponse(categorieRepository.save(categorie));
    }

    public void delete(Integer id) {
        Categorie categorie = findById(id);
        categorie.setActif(false);
        categorieRepository.save(categorie);
    }

    private Categorie findById(Integer id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categorie introuvable"));
    }

    private void ensureCodeUnique(String code, Integer currentId) {
        categorieRepository.findByCode(code)
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Le code categorie existe deja");
                });
    }

    private CategorieResponse toResponse(Categorie categorie) {
        CategorieResponse response = new CategorieResponse();
        response.setId(categorie.getId());
        response.setCode(categorie.getCode());
        response.setLibelle(categorie.getLibelle());
        response.setActif(categorie.getActif());
        return response;
    }

    private String normalizeRequired(String value) {
        return value == null ? null : value.trim();
    }
}
