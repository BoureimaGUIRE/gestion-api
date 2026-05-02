package com.gestion.controller;

import com.gestion.dto.response.UniteMesureResponse;
import com.gestion.service.UniteMesureService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/unites-mesure")
public class UniteMesureController {

    private final UniteMesureService uniteMesureService;

    public UniteMesureController(UniteMesureService uniteMesureService) {
        this.uniteMesureService = uniteMesureService;
    }

    @GetMapping
    public List<UniteMesureResponse> getAll(@RequestParam(required = false) String typeUnite) {
        return uniteMesureService.getAll(typeUnite);
    }
}
