package com.gestion.service;

import com.gestion.dto.response.UniteMesureResponse;
import com.gestion.entity.UniteMesure;
import com.gestion.repository.UniteMesureRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UniteMesureService {

    private final UniteMesureRepository uniteMesureRepository;

    public UniteMesureService(UniteMesureRepository uniteMesureRepository) {
        this.uniteMesureRepository = uniteMesureRepository;
    }

    public List<UniteMesureResponse> getAll(String typeUnite) {
        List<UniteMesure> unites = typeUnite == null || typeUnite.trim().isEmpty()
                ? uniteMesureRepository.findByActifTrue()
                : uniteMesureRepository.findByTypeUniteIgnoreCaseAndActifTrue(typeUnite.trim());

        return unites.stream()
                .map(this::toResponse)
                .toList();
    }

    private UniteMesureResponse toResponse(UniteMesure uniteMesure) {
        UniteMesureResponse response = new UniteMesureResponse();
        response.setId(uniteMesure.getId());
        response.setCode(uniteMesure.getCode());
        response.setLibelle(uniteMesure.getLibelle());
        response.setTypeUnite(uniteMesure.getTypeUnite());
        response.setActif(uniteMesure.getActif());
        response.setCreatedAt(uniteMesure.getCreatedAt());
        response.setUpdatedAt(uniteMesure.getUpdatedAt());
        return response;
    }
}
