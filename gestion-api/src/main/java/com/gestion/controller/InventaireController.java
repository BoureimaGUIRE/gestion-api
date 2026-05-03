package com.gestion.controller;

import com.gestion.dto.request.InventaireApplyEcartsRequest;
import com.gestion.dto.request.InventaireCreateRequest;
import com.gestion.dto.request.InventaireLigneUpdateRequest;
import com.gestion.dto.request.InventaireValidateRequest;
import com.gestion.dto.response.InventaireImportResultResponse;
import com.gestion.dto.response.InventaireLigneResponse;
import com.gestion.dto.response.InventaireResponse;
import com.gestion.security.JwtService;
import com.gestion.service.InventaireService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/inventaires")
public class InventaireController {

    private final InventaireService inventaireService;
    private final JwtService jwtService;

    public InventaireController(InventaireService inventaireService, JwtService jwtService) {
        this.inventaireService = inventaireService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public List<InventaireResponse> getAll(@RequestParam(required = false) String statut, HttpServletRequest request) {
        return inventaireService.getAll(currentSuccursaleId(request), statut);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventaireResponse create(@Valid @RequestBody InventaireCreateRequest requestBody, HttpServletRequest request) {
        return inventaireService.create(requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    @GetMapping("/{id}")
    public InventaireResponse getById(@PathVariable Long id, HttpServletRequest request) {
        return inventaireService.getById(id, currentSuccursaleId(request));
    }

    @GetMapping("/{id}/lignes")
    public List<InventaireLigneResponse> getLignes(@PathVariable Long id, HttpServletRequest request) {
        return inventaireService.getLignes(id, currentSuccursaleId(request));
    }

    @PutMapping("/{id}/lignes/{ligneId}")
    public InventaireLigneResponse updateLigne(@PathVariable Long id, @PathVariable Long ligneId, @Valid @RequestBody InventaireLigneUpdateRequest requestBody, HttpServletRequest request) {
        return inventaireService.updateLigne(id, ligneId, requestBody, currentSuccursaleId(request));
    }

    @GetMapping("/{id}/export-csv")
    public ResponseEntity<byte[]> exportCsv(@PathVariable Long id, HttpServletRequest request) {
        byte[] content = inventaireService.exportCsv(id, currentSuccursaleId(request)).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"inventaire-" + id + ".csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(content);
    }

    @PostMapping(value = "/{id}/import-csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public InventaireImportResultResponse importCsv(@PathVariable Long id, @RequestParam("file") MultipartFile file, HttpServletRequest request) {
        return inventaireService.importCsv(id, file, currentSuccursaleId(request));
    }

    @PutMapping("/{id}/validate")
    public InventaireResponse validate(@PathVariable Long id, @RequestBody InventaireValidateRequest requestBody, HttpServletRequest request) {
        return inventaireService.validate(id, requestBody == null ? new InventaireValidateRequest() : requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    @PutMapping("/{id}/apply-ecarts")
    public InventaireResponse applyEcarts(@PathVariable Long id, @RequestBody InventaireApplyEcartsRequest requestBody, HttpServletRequest request) {
        return inventaireService.applyEcarts(id, requestBody == null ? new InventaireApplyEcartsRequest() : requestBody, currentSuccursaleId(request), currentAgentId(request));
    }

    private Long currentSuccursaleId(HttpServletRequest request) {
        return jwtService.extractSuccursaleId(currentToken(request));
    }

    private Long currentAgentId(HttpServletRequest request) {
        return jwtService.extractAgentId(currentToken(request));
    }

    private String currentToken(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) return "";
        return authorizationHeader.substring(7);
    }
}
