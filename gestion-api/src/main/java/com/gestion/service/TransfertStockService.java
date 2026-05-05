package com.gestion.service;

import com.gestion.dto.request.TransfertStockLigneRequest;
import com.gestion.dto.request.TransfertStockRequest;
import com.gestion.dto.response.TransfertStockLigneResponse;
import com.gestion.dto.response.TransfertStockResponse;
import com.gestion.entity.Agent;
import com.gestion.entity.Article;
import com.gestion.entity.MouvementStock;
import com.gestion.entity.Stock;
import com.gestion.entity.Succursale;
import com.gestion.entity.TransfertStock;
import com.gestion.entity.TransfertStockLigne;
import com.gestion.entity.UniteMesure;
import com.gestion.repository.AgentRepository;
import com.gestion.repository.ArticleRepository;
import com.gestion.repository.MouvementStockRepository;
import com.gestion.repository.StockRepository;
import com.gestion.repository.SuccursaleRepository;
import com.gestion.repository.TransfertStockLigneRepository;
import com.gestion.repository.TransfertStockRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class TransfertStockService {

    private static final String BROUILLON = "BROUILLON";
    private static final String VALIDE = "VALIDE";
    private static final String ANNULE = "ANNULE";
    private static final Map<String, String> UNITES_DETAIL_AFFICHAGE = Map.of(
            "litre", "L",
            "kilogramme", "kg",
            "gramme", "g",
            "tonne", "t",
            "metre", "m",
            "centimetre", "cm",
            "millimetre", "mm",
            "unite", "unités"
    );

    private final TransfertStockRepository transfertStockRepository;
    private final TransfertStockLigneRepository transfertStockLigneRepository;
    private final StockRepository stockRepository;
    private final MouvementStockRepository mouvementStockRepository;
    private final ArticleRepository articleRepository;
    private final SuccursaleRepository succursaleRepository;
    private final AgentRepository agentRepository;
    private final CodeGeneratorService codeGeneratorService;
    private final JournalActiviteService journalActiviteService;

    public TransfertStockService(TransfertStockRepository transfertStockRepository,
                                 TransfertStockLigneRepository transfertStockLigneRepository,
                                 StockRepository stockRepository,
                                 MouvementStockRepository mouvementStockRepository,
                                 ArticleRepository articleRepository,
                                 SuccursaleRepository succursaleRepository,
                                 AgentRepository agentRepository,
                                 CodeGeneratorService codeGeneratorService,
                                 JournalActiviteService journalActiviteService) {
        this.transfertStockRepository = transfertStockRepository;
        this.transfertStockLigneRepository = transfertStockLigneRepository;
        this.stockRepository = stockRepository;
        this.mouvementStockRepository = mouvementStockRepository;
        this.articleRepository = articleRepository;
        this.succursaleRepository = succursaleRepository;
        this.agentRepository = agentRepository;
        this.codeGeneratorService = codeGeneratorService;
        this.journalActiviteService = journalActiviteService;
    }

    public List<TransfertStockResponse> list(Long succursaleId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        return transfertStockRepository.findBySuccursaleSourceIdOrderByDateTransfertDesc(currentSuccursaleId).stream()
                .map(transfert -> toResponse(transfert, false))
                .toList();
    }

    public TransfertStockResponse getById(Long id, Long succursaleId) {
        return toResponse(findForCurrentSuccursale(id, succursaleId), true);
    }

    @Transactional
    public TransfertStockResponse create(TransfertStockRequest request, Long succursaleId, Long agentId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        validateRequest(request, currentSuccursaleId);

        TransfertStock transfert = new TransfertStock();
        transfert.setCodeTransfert(codeGeneratorService.generateCode("TRANSFERT_STOCK"));
        transfert.setDateTransfert(LocalDateTime.now());
        transfert.setAgent(requireAgent(agentId));
        transfert.setSuccursaleSource(requireSuccursale(currentSuccursaleId));
        transfert.setSuccursaleDestination(requireSuccursale(request.getSuccursaleDestinationId()));
        transfert.setStatut(BROUILLON);
        transfert.setCommentaire(normalizeOptional(request.getCommentaire()));
        TransfertStock saved = transfertStockRepository.save(transfert);

        saveLignes(saved, request.getLignes());
        journalActiviteService.logSuccess(agentId, currentSuccursaleId, "TRANSFERT", "TRANSFERT_CREATE", "TransfertStock", saved.getId(),
                "transfert_stock", saved.getId(), saved.getCodeTransfert(), "Création du transfert " + saved.getCodeTransfert(),
                null, transfertAuditData(saved, request.getLignes().size()), null);
        return toResponse(saved, true);
    }

    @Transactional
    public TransfertStockResponse updateBrouillon(Long id, TransfertStockRequest request, Long succursaleId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        TransfertStock transfert = findForCurrentSuccursale(id, currentSuccursaleId);
        ensureBrouillon(transfert, "Seul un transfert brouillon peut être modifié");
        validateRequest(request, currentSuccursaleId);

        transfert.setSuccursaleDestination(requireSuccursale(request.getSuccursaleDestinationId()));
        transfert.setCommentaire(normalizeOptional(request.getCommentaire()));
        TransfertStock saved = transfertStockRepository.save(transfert);

        transfertStockLigneRepository.deleteByTransfertId(saved.getId());
        saveLignes(saved, request.getLignes());
        return toResponse(saved, true);
    }

    @Transactional
    public TransfertStockResponse validate(Long id, Long succursaleId, Long agentId) {
        TransfertStock transfert = findForCurrentSuccursale(id, succursaleId);
        ensureBrouillon(transfert, "Seul un transfert brouillon peut être validé");

        List<TransfertStockLigne> lignes = transfertStockLigneRepository.findByTransfertIdOrderByIdAsc(id);
        if (lignes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aucune ligne de transfert à valider");
        }

        Agent agent = requireAgent(agentId);
        LocalDateTime now = LocalDateTime.now();
        String reference = transfert.getCodeTransfert();
        List<MouvementStock> mouvements = new ArrayList<>();

        for (TransfertStockLigne ligne : lignes) {
            Stock stockSource = stockRepository.findByArticleIdAndSuccursaleId(
                            ligne.getArticle().getId(),
                            transfert.getSuccursaleSource().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Stock source introuvable pour l'article " + buildNomAffichage(ligne.getArticle())));

            if (stockSource.getQuantite().compareTo(ligne.getQuantite()) < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Quantité insuffisante pour l'article " + buildNomAffichage(ligne.getArticle()));
            }

            Stock stockDestination = stockRepository.findByArticleIdAndSuccursaleId(
                            ligne.getArticle().getId(),
                            transfert.getSuccursaleDestination().getId())
                    .orElseGet(() -> createDestinationStock(ligne.getArticle(), transfert.getSuccursaleDestination(), stockSource));

            stockSource.setQuantite(stockSource.getQuantite().subtract(ligne.getQuantite()));
            stockDestination.setQuantite(stockDestination.getQuantite().add(ligne.getQuantite()));
            stockRepository.save(stockSource);
            stockRepository.save(stockDestination);

            mouvements.add(createMouvement(stockSource, agent, "SORTIE", ligne.getQuantite(), ligne.getQuantite().negate(), reference, ligne.getCommentaire(), transfert.getId(), now));
            mouvements.add(createMouvement(stockDestination, agent, "ENTREE", ligne.getQuantite(), ligne.getQuantite(), reference, ligne.getCommentaire(), transfert.getId(), now));
        }

        mouvementStockRepository.saveAll(mouvements);
        transfert.setStatut(VALIDE);
        transfert.setValidatedAt(now);
        transfert.setValidatedBy(agent);
        TransfertStock saved = transfertStockRepository.save(transfert);
        journalActiviteService.logSuccess(agentId, succursaleId, "TRANSFERT", "TRANSFERT_VALIDATE", "TransfertStock", saved.getId(),
                "transfert_stock", saved.getId(), saved.getCodeTransfert(), "Validation du transfert " + saved.getCodeTransfert(),
                null, transfertAuditData(saved, lignes.size()), null);
        return toResponse(saved, true);
    }

    @Transactional
    public TransfertStockResponse cancel(Long id, Long succursaleId) {
        TransfertStock transfert = findForCurrentSuccursale(id, succursaleId);
        ensureBrouillon(transfert, "Seul un transfert brouillon peut être annulé");
        transfert.setStatut(ANNULE);
        TransfertStock saved = transfertStockRepository.save(transfert);
        journalActiviteService.logSuccess(null, succursaleId, "TRANSFERT", "TRANSFERT_CANCEL", "TransfertStock", saved.getId(),
                "transfert_stock", saved.getId(), saved.getCodeTransfert(), "Annulation du transfert " + saved.getCodeTransfert(),
                null, transfertAuditData(saved, transfertStockLigneRepository.findByTransfertIdOrderByIdAsc(saved.getId()).size()), null);
        return toResponse(saved, true);
    }

    private Map<String, Object> transfertAuditData(TransfertStock transfert, int nombreLignes) {
        return Map.of(
                "codeTransfert", transfert.getCodeTransfert(),
                "source", transfert.getSuccursaleSource() == null ? "" : transfert.getSuccursaleSource().getNom(),
                "destination", transfert.getSuccursaleDestination() == null ? "" : transfert.getSuccursaleDestination().getNom(),
                "statut", transfert.getStatut(),
                "nombreLignes", nombreLignes
        );
    }

    private void validateRequest(TransfertStockRequest request, Long currentSuccursaleId) {
        if (request.getSuccursaleDestinationId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Succursale destination obligatoire");
        }
        if (currentSuccursaleId.equals(request.getSuccursaleDestinationId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La succursale source et la succursale destination doivent être différentes");
        }
        if (request.getLignes() == null || request.getLignes().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Au moins une ligne de transfert est obligatoire");
        }

        Set<Long> articleIds = new HashSet<>();
        for (TransfertStockLigneRequest ligne : request.getLignes()) {
            if (ligne.getArticleId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Article obligatoire");
            }
            if (!articleIds.add(ligne.getArticleId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un article ne peut apparaître qu'une seule fois dans le transfert");
            }
            if (ligne.getQuantite() == null || ligne.getQuantite().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantité doit être supérieure à 0");
            }
            Article article = articleRepository.findById(ligne.getArticleId())
                    .filter(existing -> Boolean.TRUE.equals(existing.getActif()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Article introuvable ou inactif"));
            if (stockRepository.findByArticleIdAndSuccursaleId(article.getId(), currentSuccursaleId).isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock source introuvable pour l'article " + buildNomAffichage(article));
            }
        }
    }

    private void saveLignes(TransfertStock transfert, List<TransfertStockLigneRequest> lignesRequest) {
        List<TransfertStockLigne> lignes = lignesRequest.stream().map(request -> {
            TransfertStockLigne ligne = new TransfertStockLigne();
            ligne.setTransfert(transfert);
            ligne.setArticle(articleRepository.findById(request.getArticleId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Article introuvable")));
            ligne.setQuantite(request.getQuantite());
            ligne.setCommentaire(normalizeOptional(request.getCommentaire()));
            return ligne;
        }).toList();
        transfertStockLigneRepository.saveAll(lignes);
    }

    private Stock createDestinationStock(Article article, Succursale succursaleDestination, Stock stockSource) {
        Stock stock = new Stock();
        stock.setArticle(article);
        stock.setSuccursale(succursaleDestination);
        stock.setQuantite(BigDecimal.ZERO);
        stock.setSeuilAlerte(stockSource.getSeuilAlerte() == null ? BigDecimal.ZERO : stockSource.getSeuilAlerte());
        return stockRepository.save(stock);
    }

    private MouvementStock createMouvement(Stock stock,
                                           Agent agent,
                                           String typeMouvement,
                                           BigDecimal quantite,
                                           BigDecimal signeEcart,
                                           String reference,
                                           String commentaire,
                                           Long transfertId,
                                           LocalDateTime now) {
        MouvementStock mouvement = new MouvementStock();
        mouvement.setStock(stock);
        mouvement.setAgent(agent);
        mouvement.setTypeMouvement(typeMouvement);
        mouvement.setQuantite(quantite);
        mouvement.setSigneEcart(signeEcart);
        mouvement.setDateMouvement(now);
        mouvement.setReference(reference);
        mouvement.setCommentaire(normalizeOptional(commentaire));
        mouvement.setTransfertId(transfertId);
        return mouvement;
    }

    private TransfertStock findForCurrentSuccursale(Long id, Long succursaleId) {
        return transfertStockRepository.findByIdAndSuccursaleSourceId(id, requireSuccursaleId(succursaleId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transfert introuvable"));
    }

    private void ensureBrouillon(TransfertStock transfert, String message) {
        if (!BROUILLON.equals(transfert.getStatut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private Succursale requireSuccursale(Long succursaleId) {
        return succursaleRepository.findById(succursaleId)
                .filter(succursale -> Boolean.TRUE.equals(succursale.getActif()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Succursale introuvable ou inactive"));
    }

    private Agent requireAgent(Long agentId) {
        if (agentId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Agent connecté introuvable");
        }
        return agentRepository.findById(agentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Agent connecté introuvable"));
    }

    private Long requireSuccursaleId(Long succursaleId) {
        if (succursaleId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Aucune succursale sélectionnée dans la session");
        }
        return succursaleId;
    }

    private TransfertStockResponse toResponse(TransfertStock transfert, boolean includeLignes) {
        TransfertStockResponse response = new TransfertStockResponse();
        response.setId(transfert.getId());
        response.setCodeTransfert(transfert.getCodeTransfert());
        response.setDateTransfert(transfert.getDateTransfert());
        response.setStatut(transfert.getStatut());
        response.setCommentaire(transfert.getCommentaire());
        response.setCreeParNom(formatAgentName(transfert.getAgent()));
        response.setCreatedAt(transfert.getCreatedAt());
        response.setValidatedAt(transfert.getValidatedAt());
        response.setValidatedByNom(formatAgentName(transfert.getValidatedBy()));
        response.setVersion(transfert.getVersion());
        response.setNombreLignes(transfertStockLigneRepository.countByTransfertId(transfert.getId()));

        if (transfert.getSuccursaleSource() != null) {
            response.setSuccursaleSourceId(transfert.getSuccursaleSource().getId());
            response.setSuccursaleSourceCode(transfert.getSuccursaleSource().getCodeSuccursale());
            response.setSuccursaleSourceNom(transfert.getSuccursaleSource().getNom());
        }
        if (transfert.getSuccursaleDestination() != null) {
            response.setSuccursaleDestinationId(transfert.getSuccursaleDestination().getId());
            response.setSuccursaleDestinationCode(transfert.getSuccursaleDestination().getCodeSuccursale());
            response.setSuccursaleDestinationNom(transfert.getSuccursaleDestination().getNom());
        }
        if (includeLignes) {
            response.setLignes(transfertStockLigneRepository.findByTransfertIdOrderByIdAsc(transfert.getId()).stream()
                    .map(this::toLigneResponse)
                    .toList());
        }
        return response;
    }

    private TransfertStockLigneResponse toLigneResponse(TransfertStockLigne ligne) {
        TransfertStockLigneResponse response = new TransfertStockLigneResponse();
        Article article = ligne.getArticle();
        response.setId(ligne.getId());
        response.setArticleId(article.getId());
        response.setArticleCode(article.getCodeArticle());
        response.setArticleNom(article.getNom());
        response.setArticleNomAffichage(buildNomAffichage(article));
        response.setArticleMarque(article.getMarque());
        if (article.getCategorie() != null) {
            response.setCategorieLibelle(article.getCategorie().getLibelle());
        }
        if (article.getUniteStock() != null) {
            response.setUniteStockLibelle(article.getUniteStock().getLibelle());
        }
        response.setQuantite(ligne.getQuantite());
        response.setCommentaire(ligne.getCommentaire());
        return response;
    }

    private String formatAgentName(Agent agent) {
        return agent == null ? null : agent.getPrenom() + " " + agent.getNom();
    }

    private String normalizeOptional(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private String buildNomAffichage(Article article) {
        if (article.getUniteStock() == null || article.getUniteDetail() == null || article.getQuantiteParUnite() == null) {
            return article.getNom();
        }
        String uniteStock = article.getUniteStock().getLibelle() == null ? null : article.getUniteStock().getLibelle().toLowerCase(Locale.ROOT);
        String uniteDetail = formatUniteDetail(article.getUniteDetail());
        if (uniteStock == null || uniteDetail == null) {
            return article.getNom();
        }
        return article.getNom()
                + " "
                + uniteStock
                + " de "
                + article.getQuantiteParUnite().stripTrailingZeros().toPlainString()
                + " "
                + uniteDetail;
    }

    private String formatUniteDetail(UniteMesure uniteMesure) {
        String libelle = uniteMesure.getLibelle();
        String code = uniteMesure.getCode();
        String normalizedLibelle = normalizeForLookup(libelle);
        if (UNITES_DETAIL_AFFICHAGE.containsKey(normalizedLibelle)) {
            return UNITES_DETAIL_AFFICHAGE.get(normalizedLibelle);
        }
        if (code != null && !code.trim().isEmpty()) {
            return code.trim();
        }
        return libelle;
    }

    private String normalizeForLookup(String value) {
        if (value == null) {
            return "";
        }
        return Normalizer.normalize(value.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }
}
