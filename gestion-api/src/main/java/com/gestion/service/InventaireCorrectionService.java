package com.gestion.service;

import com.gestion.dto.request.InventaireCorrectionCreateRequest;
import com.gestion.dto.request.InventaireCorrectionTraiterRequest;
import com.gestion.dto.response.InventaireCorrectionLigneResponse;
import com.gestion.dto.response.InventaireCorrectionResponse;
import com.gestion.entity.Agent;
import com.gestion.entity.Article;
import com.gestion.entity.Inventaire;
import com.gestion.entity.InventaireCorrection;
import com.gestion.entity.InventaireCorrectionLigne;
import com.gestion.entity.InventaireLigne;
import com.gestion.entity.MouvementStock;
import com.gestion.entity.Stock;
import com.gestion.entity.UniteMesure;
import com.gestion.repository.AgentRepository;
import com.gestion.repository.InventaireCorrectionLigneRepository;
import com.gestion.repository.InventaireCorrectionRepository;
import com.gestion.repository.InventaireLigneRepository;
import com.gestion.repository.InventaireRepository;
import com.gestion.repository.MouvementStockRepository;
import com.gestion.repository.StockRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class InventaireCorrectionService {
    private static final String EN_ATTENTE = "EN_ATTENTE";
    private static final String VALIDEE = "VALIDEE";
    private static final String REJETEE = "REJETEE";
    private static final String VALIDE = "VALIDE";
    private static final Map<String, String> UNITES_DETAIL_AFFICHAGE = Map.of(
            "litre", "L", "kilogramme", "kg", "gramme", "g", "tonne", "t",
            "metre", "m", "centimetre", "cm", "millimetre", "mm", "unite", "unités"
    );

    private final InventaireCorrectionRepository correctionRepository;
    private final InventaireCorrectionLigneRepository correctionLigneRepository;
    private final InventaireRepository inventaireRepository;
    private final InventaireLigneRepository inventaireLigneRepository;
    private final StockRepository stockRepository;
    private final MouvementStockRepository mouvementStockRepository;
    private final AgentRepository agentRepository;
    private final JournalActiviteService journalActiviteService;

    public InventaireCorrectionService(InventaireCorrectionRepository correctionRepository,
                                       InventaireCorrectionLigneRepository correctionLigneRepository,
                                       InventaireRepository inventaireRepository,
                                       InventaireLigneRepository inventaireLigneRepository,
                                       StockRepository stockRepository,
                                       MouvementStockRepository mouvementStockRepository,
                                       AgentRepository agentRepository,
                                       JournalActiviteService journalActiviteService) {
        this.correctionRepository = correctionRepository;
        this.correctionLigneRepository = correctionLigneRepository;
        this.inventaireRepository = inventaireRepository;
        this.inventaireLigneRepository = inventaireLigneRepository;
        this.stockRepository = stockRepository;
        this.mouvementStockRepository = mouvementStockRepository;
        this.agentRepository = agentRepository;
        this.journalActiviteService = journalActiviteService;
    }

    public List<InventaireCorrectionResponse> getAll(Long succursaleId, String statut) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        List<InventaireCorrection> corrections = normalizeOptional(statut) == null
                ? correctionRepository.findByInventaireSuccursaleIdOrderByDateDemandeDesc(currentSuccursaleId)
                : correctionRepository.findByInventaireSuccursaleIdAndStatutOrderByDateDemandeDesc(currentSuccursaleId, statut.trim());
        return corrections.stream().map(correction -> toResponse(correction, false)).toList();
    }

    public InventaireCorrectionResponse getById(Long id, Long succursaleId) {
        return toResponse(findCorrectionForSuccursale(id, succursaleId), true);
    }

    @Transactional
    public InventaireCorrectionResponse create(InventaireCorrectionCreateRequest request, Long succursaleId, Long agentId) {
        Inventaire inventaire = inventaireRepository.findByIdAndSuccursaleId(request.getInventaireId(), requireSuccursaleId(succursaleId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventaire introuvable"));
        if (!VALIDE.equals(inventaire.getStatut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une correction ne peut être créée que pour un inventaire validé");
        }
        if (request.getLignes() == null || request.getLignes().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez sélectionner au moins une ligne à corriger");
        }

        InventaireCorrection correction = new InventaireCorrection();
        correction.setInventaire(inventaire);
        correction.setDemandeParAgent(requireAgent(agentId));
        correction.setMotif(request.getMotif().trim());
        correction.setStatut(EN_ATTENTE);
        correction.setTypeCorrection(normalizeOptional(request.getTypeCorrection()));
        correction.setPriorite(normalizePriorite(request.getPriorite()));
        InventaireCorrection saved = correctionRepository.save(correction);

        List<InventaireCorrectionLigne> lignes = new ArrayList<>();
        for (InventaireCorrectionCreateRequest.Ligne requestLigne : request.getLignes()) {
            if (requestLigne.getQuantitePhysiqueApres().compareTo(BigDecimal.ZERO) < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La nouvelle quantité physique doit être positive ou égale à 0");
            }
            InventaireLigne ligne = inventaireLigneRepository.findByIdAndInventaireId(requestLigne.getInventaireLigneId(), inventaire.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une ligne ne correspond pas à cet inventaire"));
            BigDecimal ecartApres = requestLigne.getQuantitePhysiqueApres().subtract(ligne.getQuantiteTheorique());
            InventaireCorrectionLigne correctionLigne = new InventaireCorrectionLigne();
            correctionLigne.setCorrection(saved);
            correctionLigne.setInventaireLigne(ligne);
            correctionLigne.setStock(ligne.getStock());
            correctionLigne.setQuantitePhysiqueAvant(ligne.getQuantitePhysique());
            correctionLigne.setQuantitePhysiqueApres(requestLigne.getQuantitePhysiqueApres());
            correctionLigne.setEcartAvant(ligne.getEcart());
            correctionLigne.setEcartApres(ecartApres);
            correctionLigne.setCommentaire(normalizeOptional(requestLigne.getCommentaire()));
            lignes.add(correctionLigne);
        }
        correctionLigneRepository.saveAll(lignes);
        journalActiviteService.logSuccess(agentId, succursaleId, "INVENTAIRE_CORRECTION", "INVENTAIRE_CORRECTION_CREATE",
                "InventaireCorrection", saved.getId(), "inventaire_correction", saved.getId(), "CORRECTION-" + saved.getId(),
                "Création de la correction d'inventaire " + saved.getId(), null, correctionAuditData(saved, lignes.size()), null);
        return toResponse(saved, true);
    }

    @Transactional
    public InventaireCorrectionResponse valider(Long id, InventaireCorrectionTraiterRequest request, Long succursaleId, Long agentId) {
        InventaireCorrection correction = findCorrectionForSuccursale(id, succursaleId);
        ensurePending(correction);
        Agent agent = requireAgent(agentId);
        LocalDateTime now = LocalDateTime.now();
        String commentaire = normalizeOptional(request.getCommentaireTraitement());
        boolean ecartsDejaAppliques = Boolean.TRUE.equals(correction.getInventaire().getEcartsAppliques());
        List<Stock> stocks = new ArrayList<>();
        List<MouvementStock> mouvements = new ArrayList<>();
        for (InventaireCorrectionLigne correctionLigne : correctionLigneRepository.findByCorrectionIdOrderByStockArticleNomAsc(id)) {
            InventaireLigne ligne = correctionLigne.getInventaireLigne();
            ligne.setQuantitePhysique(correctionLigne.getQuantitePhysiqueApres());
            ligne.setEcart(correctionLigne.getEcartApres());
            inventaireLigneRepository.save(ligne);
            if (ecartsDejaAppliques) {
                BigDecimal differenceStock = correctionLigne.getQuantitePhysiqueApres().subtract(correctionLigne.getQuantitePhysiqueAvant());
                if (differenceStock.compareTo(BigDecimal.ZERO) != 0) {
                    Stock stock = correctionLigne.getStock();
                    stock.setQuantite(stock.getQuantite().add(differenceStock));
                    stocks.add(stock);
                    MouvementStock mouvement = new MouvementStock();
                    mouvement.setStock(stock);
                    mouvement.setAgent(agent);
                    mouvement.setTypeMouvement("AJUSTEMENT");
                    mouvement.setQuantite(differenceStock.abs());
                    mouvement.setSigneEcart(differenceStock);
                    mouvement.setDateMouvement(now);
                    mouvement.setReference("CORRECTION-INVENTAIRE-" + correction.getId());
                    mouvement.setCommentaire(commentaire);
                    mouvement.setCorrectionId(correction.getId());
                    mouvements.add(mouvement);
                }
            }
        }
        stockRepository.saveAll(stocks);
        mouvementStockRepository.saveAll(mouvements);
        correction.setStatut(VALIDEE);
        correction.setTraiteParAgent(agent);
        correction.setDateTraitement(now);
        correction.setCommentaireTraitement(commentaire);
        InventaireCorrection saved = correctionRepository.save(correction);
        journalActiviteService.logSuccess(agentId, succursaleId, "INVENTAIRE_CORRECTION", "INVENTAIRE_CORRECTION_VALIDATE",
                "InventaireCorrection", saved.getId(), "inventaire_correction", saved.getId(), "CORRECTION-" + saved.getId(),
                "Validation de la correction d'inventaire " + saved.getId(), null, correctionAuditData(saved, null),
                Map.of("commentaireTraitement", commentaire == null ? "" : commentaire));
        return toResponse(saved, true);
    }

    @Transactional
    public InventaireCorrectionResponse rejeter(Long id, InventaireCorrectionTraiterRequest request, Long succursaleId, Long agentId) {
        InventaireCorrection correction = findCorrectionForSuccursale(id, succursaleId);
        ensurePending(correction);
        correction.setStatut(REJETEE);
        correction.setTraiteParAgent(requireAgent(agentId));
        correction.setDateTraitement(LocalDateTime.now());
        correction.setCommentaireTraitement(normalizeOptional(request.getCommentaireTraitement()));
        InventaireCorrection saved = correctionRepository.save(correction);
        journalActiviteService.logSuccess(agentId, succursaleId, "INVENTAIRE_CORRECTION", "INVENTAIRE_CORRECTION_REJECT",
                "InventaireCorrection", saved.getId(), "inventaire_correction", saved.getId(), "CORRECTION-" + saved.getId(),
                "Rejet de la correction d'inventaire " + saved.getId(), null, correctionAuditData(saved, null),
                Map.of("commentaireTraitement", saved.getCommentaireTraitement() == null ? "" : saved.getCommentaireTraitement()));
        return toResponse(saved, true);
    }

    private Map<String, Object> correctionAuditData(InventaireCorrection correction, Integer totalLignes) {
        return Map.of(
                "correctionId", correction.getId(),
                "inventaireId", correction.getInventaire() == null ? 0 : correction.getInventaire().getId(),
                "statut", correction.getStatut(),
                "motif", correction.getMotif() == null ? "" : correction.getMotif(),
                "totalLignes", totalLignes == null ? 0 : totalLignes
        );
    }

    private InventaireCorrection findCorrectionForSuccursale(Long id, Long succursaleId) {
        return correctionRepository.findByIdAndInventaireSuccursaleId(id, requireSuccursaleId(succursaleId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Correction introuvable"));
    }

    private void ensurePending(InventaireCorrection correction) {
        if (!EN_ATTENTE.equals(correction.getStatut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cette correction a déjà été traitée");
        }
    }

    private InventaireCorrectionResponse toResponse(InventaireCorrection correction, boolean includeLignes) {
        InventaireCorrectionResponse response = new InventaireCorrectionResponse();
        response.setId(correction.getId());
        response.setInventaireId(correction.getInventaire().getId());
        response.setDateInventaire(correction.getInventaire().getDateInventaire());
        response.setSuccursaleNom(correction.getInventaire().getSuccursale().getNom());
        response.setDemandeParNom(formatAgentName(correction.getDemandeParAgent()));
        response.setDateDemande(correction.getDateDemande());
        response.setMotif(correction.getMotif());
        response.setStatut(correction.getStatut());
        response.setTraiteParNom(formatAgentName(correction.getTraiteParAgent()));
        response.setDateTraitement(correction.getDateTraitement());
        response.setCommentaireTraitement(correction.getCommentaireTraitement());
        response.setTypeCorrection(correction.getTypeCorrection());
        response.setPriorite(correction.getPriorite());
        response.setTotalLignes(correctionLigneRepository.countByCorrectionId(correction.getId()));
        if (includeLignes) {
            response.setLignes(correctionLigneRepository.findByCorrectionIdOrderByStockArticleNomAsc(correction.getId()).stream()
                    .map(this::toLigneResponse)
                    .toList());
        }
        return response;
    }

    private InventaireCorrectionLigneResponse toLigneResponse(InventaireCorrectionLigne ligne) {
        InventaireCorrectionLigneResponse response = new InventaireCorrectionLigneResponse();
        Article article = ligne.getStock().getArticle();
        response.setId(ligne.getId());
        response.setCorrectionId(ligne.getCorrection().getId());
        response.setInventaireLigneId(ligne.getInventaireLigne().getId());
        response.setStockId(ligne.getStock().getId());
        response.setArticleCode(article.getCodeArticle());
        response.setArticleNomAffichage(buildNomAffichage(article));
        response.setMarque(article.getMarque());
        if (article.getCategorie() != null) response.setCategorieLibelle(article.getCategorie().getLibelle());
        if (article.getUniteStock() != null) response.setUniteStockLibelle(article.getUniteStock().getLibelle());
        response.setQuantiteTheorique(ligne.getInventaireLigne().getQuantiteTheorique());
        response.setQuantitePhysiqueAvant(ligne.getQuantitePhysiqueAvant());
        response.setQuantitePhysiqueApres(ligne.getQuantitePhysiqueApres());
        response.setEcartAvant(ligne.getEcartAvant());
        response.setEcartApres(ligne.getEcartApres());
        response.setCommentaire(ligne.getCommentaire());
        return response;
    }

    private String normalizePriorite(String priorite) {
        String normalized = normalizeOptional(priorite);
        if (normalized == null) return "NORMALE";
        if (!"NORMALE".equals(normalized) && !"HAUTE".equals(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Priorité invalide");
        }
        return normalized;
    }

    private Long requireSuccursaleId(Long succursaleId) {
        if (succursaleId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Aucune succursale sélectionnée dans la session");
        return succursaleId;
    }

    private Agent requireAgent(Long agentId) {
        if (agentId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Agent connecté introuvable");
        return agentRepository.findById(agentId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Agent connecté introuvable"));
    }

    private String normalizeOptional(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private String formatAgentName(Agent agent) {
        return agent == null ? null : agent.getPrenom() + " " + agent.getNom();
    }

    private String buildNomAffichage(Article article) {
        if (article.getUniteStock() == null || article.getUniteDetail() == null || article.getQuantiteParUnite() == null) return article.getNom();
        String uniteStock = article.getUniteStock().getLibelle() == null ? null : article.getUniteStock().getLibelle().toLowerCase(Locale.ROOT);
        String uniteDetail = formatUniteDetail(article.getUniteDetail());
        if (uniteStock == null || uniteDetail == null) return article.getNom();
        return article.getNom() + " " + uniteStock + " de " + article.getQuantiteParUnite().stripTrailingZeros().toPlainString() + " " + uniteDetail;
    }

    private String formatUniteDetail(UniteMesure uniteMesure) {
        String libelle = uniteMesure.getLibelle();
        String code = uniteMesure.getCode();
        String normalizedLibelle = normalizeForLookup(libelle);
        if (UNITES_DETAIL_AFFICHAGE.containsKey(normalizedLibelle)) return UNITES_DETAIL_AFFICHAGE.get(normalizedLibelle);
        if (code != null && !code.trim().isEmpty()) return code.trim();
        return libelle;
    }

    private String normalizeForLookup(String value) {
        if (value == null) return "";
        return Normalizer.normalize(value.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
