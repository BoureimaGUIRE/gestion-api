package com.gestion.service;

import com.gestion.dto.request.StockInitRequest;
import com.gestion.dto.request.StockUpdateRequest;
import com.gestion.dto.response.MouvementStockResponse;
import com.gestion.dto.response.StockAvailableArticleResponse;
import com.gestion.dto.response.StockResponse;
import com.gestion.entity.Agent;
import com.gestion.entity.Article;
import com.gestion.entity.MouvementStock;
import com.gestion.entity.Stock;
import com.gestion.entity.Succursale;
import com.gestion.entity.UniteMesure;
import com.gestion.repository.AgentRepository;
import com.gestion.repository.ArticleRepository;
import com.gestion.repository.MouvementStockRepository;
import com.gestion.repository.StockRepository;
import com.gestion.repository.SuccursaleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class StockService {

    private static final Map<String, String> UNITES_DETAIL_AFFICHAGE = Map.of(
            "litre", "L",
            "kilogramme", "kg",
            "gramme", "g",
            "tonne", "t",
            "metre", "m",
            "centimetre", "cm",
            "millimetre", "mm",
            "unite", "unites"
    );

    private final StockRepository stockRepository;
    private final MouvementStockRepository mouvementStockRepository;
    private final ArticleRepository articleRepository;
    private final SuccursaleRepository succursaleRepository;
    private final AgentRepository agentRepository;
    private final JournalActiviteService journalActiviteService;

    public StockService(StockRepository stockRepository,
                        MouvementStockRepository mouvementStockRepository,
                        ArticleRepository articleRepository,
                        SuccursaleRepository succursaleRepository,
                        AgentRepository agentRepository,
                        JournalActiviteService journalActiviteService) {
        this.stockRepository = stockRepository;
        this.mouvementStockRepository = mouvementStockRepository;
        this.articleRepository = articleRepository;
        this.succursaleRepository = succursaleRepository;
        this.agentRepository = agentRepository;
        this.journalActiviteService = journalActiviteService;
    }

    public List<StockResponse> getAll(Long succursaleId) {
        return stockRepository.findBySuccursaleId(requireSuccursaleId(succursaleId)).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<StockResponse> getLow(Long succursaleId) {
        return stockRepository.findLowBySuccursaleId(requireSuccursaleId(succursaleId)).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<MouvementStockResponse> getMouvements(Long succursaleId) {
        return mouvementStockRepository.findTop30ByStockSuccursaleIdOrderByDateMouvementDesc(requireSuccursaleId(succursaleId)).stream()
                .map(this::toMouvementResponse)
                .toList();
    }

    public List<StockAvailableArticleResponse> getArticlesDisponibles(Long succursaleId) {
        return articleRepository.findActiveAvailableForStockBySuccursaleId(requireSuccursaleId(succursaleId)).stream()
                .map(this::toAvailableArticleResponse)
                .toList();
    }

    @Transactional
    public StockResponse init(StockInitRequest request, Long succursaleId, Long agentId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);

        if (stockRepository.existsByArticleIdAndSuccursaleId(request.getArticleId(), currentSuccursaleId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le stock existe deja pour cet article dans cette succursale");
        }

        Article article = articleRepository.findById(request.getArticleId())
                .filter(existing -> Boolean.TRUE.equals(existing.getActif()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Article introuvable ou inactif"));
        Succursale succursale = succursaleRepository.findById(currentSuccursaleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Succursale introuvable"));

        Stock stock = new Stock();
        stock.setArticle(article);
        stock.setSuccursale(succursale);
        stock.setQuantite(request.getQuantite());
        stock.setSeuilAlerte(request.getSeuilAlerte());

        Stock saved = stockRepository.save(stock);

        createMouvement(saved, findAgent(agentId), "ENTREE", request.getQuantite(), BigDecimal.ONE, "INITIALISATION_STOCK", request.getCommentaire());
        journalActiviteService.logSuccess(agentId, currentSuccursaleId, "STOCK", "STOCK_INIT", "Stock", saved.getId(),
                "stock", saved.getId(), article.getCodeArticle(), "Initialisation du stock de l'article " + article.getCodeArticle(),
                null, stockAuditData(saved), Map.of("commentaire", request.getCommentaire() == null ? "" : request.getCommentaire()));

        return toResponse(saved);
    }

    @Transactional
    public StockResponse update(Long id, StockUpdateRequest request, Long succursaleId, Long agentId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stock introuvable"));

        if (stock.getSuccursale() == null || !currentSuccursaleId.equals(stock.getSuccursale().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce stock n'appartient pas a la succursale courante");
        }

        BigDecimal ancienneQuantite = stock.getQuantite();
        BigDecimal ancienSeuil = stock.getSeuilAlerte();
        BigDecimal nouvelleQuantite = request.getQuantite();
        boolean quantiteModifiee = nouvelleQuantite != null && nouvelleQuantite.compareTo(ancienneQuantite) != 0;

        if (quantiteModifiee && normalizeOptional(request.getCommentaire()) == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Commentaire obligatoire si la quantite est modifiee");
        }

        if (request.getSeuilAlerte() != null) {
            stock.setSeuilAlerte(request.getSeuilAlerte());
        }

        if (quantiteModifiee) {
            stock.setQuantite(nouvelleQuantite);
        }

        Stock saved = stockRepository.save(stock);

        if (quantiteModifiee) {
            BigDecimal ecart = nouvelleQuantite.subtract(ancienneQuantite);
            String typeMouvement = ecart.compareTo(BigDecimal.ZERO) > 0 ? "ENTREE" : "SORTIE";
            BigDecimal signe = ecart.compareTo(BigDecimal.ZERO) > 0 ? BigDecimal.ONE : BigDecimal.ONE.negate();
            createMouvement(saved, findAgent(agentId), typeMouvement, ecart.abs(), signe, "MISE_A_JOUR_STOCK", request.getCommentaire());
        }
        journalActiviteService.logSuccess(agentId, currentSuccursaleId, "STOCK", "STOCK_UPDATE", "Stock", saved.getId(),
                "stock", saved.getId(), saved.getArticle().getCodeArticle(), "Mise à jour du stock de l'article " + saved.getArticle().getCodeArticle(),
                stockAuditData(ancienneQuantite, ancienSeuil), stockAuditData(saved),
                Map.of("commentaire", request.getCommentaire() == null ? "" : request.getCommentaire()));

        return toResponse(saved);
    }

    private Map<String, Object> stockAuditData(Stock stock) {
        return stockAuditData(stock.getQuantite(), stock.getSeuilAlerte(), stock);
    }

    private Map<String, Object> stockAuditData(BigDecimal quantite, BigDecimal seuilAlerte) {
        return stockAuditData(quantite, seuilAlerte, null);
    }

    private Map<String, Object> stockAuditData(BigDecimal quantite, BigDecimal seuilAlerte, Stock stock) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("articleId", stock == null || stock.getArticle() == null ? null : stock.getArticle().getId());
        data.put("articleCode", stock == null || stock.getArticle() == null ? null : stock.getArticle().getCodeArticle());
        data.put("quantite", quantite);
        data.put("seuilAlerte", seuilAlerte);
        data.put("succursaleId", stock == null || stock.getSuccursale() == null ? null : stock.getSuccursale().getId());
        return data;
    }

    private void createMouvement(Stock stock,
                                 Agent agent,
                                 String typeMouvement,
                                 BigDecimal quantite,
                                 BigDecimal signe,
                                 String reference,
                                 String commentaire) {
        MouvementStock mouvement = new MouvementStock();
        mouvement.setStock(stock);
        mouvement.setAgent(agent);
        mouvement.setTypeMouvement(typeMouvement);
        mouvement.setQuantite(quantite);
        mouvement.setSigneEcart(signe);
        mouvement.setDateMouvement(LocalDateTime.now());
        mouvement.setReference(reference);
        mouvement.setCommentaire(normalizeOptional(commentaire));
        mouvementStockRepository.save(mouvement);
    }

    private StockResponse toResponse(Stock stock) {
        StockResponse response = new StockResponse();
        Article article = stock.getArticle();
        Succursale succursale = stock.getSuccursale();

        response.setId(stock.getId());
        response.setQuantite(stock.getQuantite());
        response.setSeuilAlerte(stock.getSeuilAlerte());
        response.setAlerteStock(stock.getQuantite() != null
                && stock.getSeuilAlerte() != null
                && stock.getQuantite().compareTo(stock.getSeuilAlerte()) <= 0);
        response.setUpdatedAt(stock.getUpdatedAt());
        response.setVersion(stock.getVersion());

        if (article != null) {
            response.setArticleId(article.getId());
            response.setArticleCode(article.getCodeArticle());
            response.setArticleCodeBarre(article.getCodeBarre());
            response.setArticleNom(article.getNom());
            response.setArticleNomAffichage(buildNomAffichage(article));
            response.setArticleMarque(article.getMarque());
            response.setQuantiteParUnite(article.getQuantiteParUnite());

            if (article.getCategorie() != null) {
                response.setCategorieLibelle(article.getCategorie().getLibelle());
            }

            if (article.getUniteStock() != null) {
                response.setUniteStockLibelle(article.getUniteStock().getLibelle());
            }

            if (article.getUniteDetail() != null) {
                response.setUniteDetailLibelle(article.getUniteDetail().getLibelle());
            }
        }

        if (succursale != null) {
            response.setSuccursaleId(succursale.getId());
            response.setSuccursaleCode(succursale.getCodeSuccursale());
            response.setSuccursaleNom(succursale.getNom());
        }

        return response;
    }

    private MouvementStockResponse toMouvementResponse(MouvementStock mouvement) {
        MouvementStockResponse response = new MouvementStockResponse();
        Article article = mouvement.getStock() == null ? null : mouvement.getStock().getArticle();
        Agent agent = mouvement.getAgent();

        response.setId(mouvement.getId());
        response.setDateMouvement(mouvement.getDateMouvement());
        response.setArticle(article == null ? "-" : buildNomAffichage(article));
        response.setTypeMouvement(mouvement.getTypeMouvement());
        response.setQuantite(mouvement.getQuantite());
        response.setSigneEcart(mouvement.getSigneEcart());
        response.setAgent(agent == null ? "-" : agent.getPrenom() + " " + agent.getNom());
        response.setReference(mouvement.getReference());
        response.setCommentaire(mouvement.getCommentaire());
        return response;
    }

    private StockAvailableArticleResponse toAvailableArticleResponse(Article article) {
        StockAvailableArticleResponse response = new StockAvailableArticleResponse();
        response.setId(article.getId());
        response.setCodeArticle(article.getCodeArticle());
        response.setNom(article.getNom());
        response.setNomAffichage(buildNomAffichage(article));
        response.setMarque(article.getMarque());
        response.setCodeBarre(article.getCodeBarre());
        response.setQuantiteParUnite(article.getQuantiteParUnite());

        if (article.getCategorie() != null) {
            response.setCategorieLibelle(article.getCategorie().getLibelle());
        }

        if (article.getUniteStock() != null) {
            response.setUniteStockLibelle(article.getUniteStock().getLibelle());
        }

        if (article.getUniteDetail() != null) {
            response.setUniteDetailLibelle(article.getUniteDetail().getLibelle());
        }

        return response;
    }

    private Agent findAgent(Long agentId) {
        if (agentId == null) {
            return null;
        }

        return agentRepository.findById(agentId).orElse(null);
    }

    private Long requireSuccursaleId(Long succursaleId) {
        if (succursaleId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Aucune succursale sélectionnée dans la session");
        }

        return succursaleId;
    }

    private String buildNomAffichage(Article article) {
        if (article.getUniteStock() == null
                || article.getUniteDetail() == null
                || article.getQuantiteParUnite() == null) {
            return article.getNom();
        }

        String uniteStock = article.getUniteStock().getLibelle() == null
                ? null
                : article.getUniteStock().getLibelle().toLowerCase(Locale.ROOT);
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

    private String normalizeOptional(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }
}
