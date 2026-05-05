package com.gestion.controller;

import com.gestion.dto.response.JournalActiviteDetailResponse;
import com.gestion.dto.response.JournalActiviteResponse;
import com.gestion.service.JournalActiviteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/journal-activite")
public class JournalActiviteController {

    private final JournalActiviteService journalActiviteService;

    public JournalActiviteController(JournalActiviteService journalActiviteService) {
        this.journalActiviteService = journalActiviteService;
    }

    @GetMapping
    public Page<JournalActiviteResponse> list(
            @RequestParam(required = false) String dateDebut,
            @RequestParam(required = false) String dateFin,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Long agentId,
            @RequestParam(required = false) Long succursaleId,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String niveau,
            @RequestParam(required = false) String referenceCible,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.DESC, "dateAction"));
        return journalActiviteService.search(dateDebut, dateFin, module, action, agentId, succursaleId, statut, niveau, referenceCible, pageable);
    }

    @GetMapping("/modules")
    public List<String> getModules() {
        return journalActiviteService.getModules();
    }

    @GetMapping("/actions")
    public List<String> getActions() {
        return journalActiviteService.getActions();
    }

    @GetMapping("/{id}")
    public JournalActiviteDetailResponse getById(@PathVariable Long id) {
        return journalActiviteService.getById(id);
    }
}
