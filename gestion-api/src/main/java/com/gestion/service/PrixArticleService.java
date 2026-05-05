package com.gestion.service;

import com.gestion.dto.request.PrixArticleClotureRequest;
import com.gestion.dto.request.PrixArticleCreateRequest;
import com.gestion.dto.response.PrixArticleResponse;
import com.gestion.dto.response.StockAvailableArticleResponse;
import com.gestion.entity.Agent;
import com.gestion.entity.Article;
import com.gestion.entity.PrixArticle;
import com.gestion.entity.Succursale;
import com.gestion.entity.UniteMesure;
import com.gestion.repository.AgentRepository;
import com.gestion.repository.ArticleRepository;
import com.gestion.repository.PrixArticleRepository;
import com.gestion.repository.SuccursaleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class PrixArticleService {

    private static final String MOTIF_REMPLACEMENT = "Remplacement automatique par un nouveau prix";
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

    private final PrixArticleRepository prixArticleRepository;
    private final ArticleRepository articleRepository;
    private final SuccursaleRepository succursaleRepository;
    private final AgentRepository agentRepository;
    private final JournalActiviteService journalActiviteService;

    public PrixArticleService(PrixArticleRepository prixArticleRepository,
                              ArticleRepository articleRepository,
                              SuccursaleRepository succursaleRepository,
                              AgentRepository agentRepository,
                              JournalActiviteService journalActiviteService) {
        this.prixArticleRepository = prixArticleRepository;
        this.articleRepository = articleRepository;
        this.succursaleRepository = succursaleRepository;
        this.agentRepository = agentRepository;
        this.journalActiviteService = journalActiviteService;
    }

    public List<PrixArticleResponse> getAll(Long succursaleId, boolean includeHistorique) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        List<PrixArticle> prix = includeHistorique
                ? prixArticleRepository.findBySuccursaleIdOrderByArticleNomAscDateDebutDesc(currentSuccursaleId)
                : prixArticleRepository.findBySuccursaleIdAndActifTrueOrderByArticleNomAsc(currentSuccursaleId);

        return prix.stream().map(this::toResponse).toList();
    }

    public List<PrixArticleResponse> getHistoriqueArticle(Long articleId, Long succursaleId) {
        return prixArticleRepository.findByArticleIdAndSuccursaleIdOrderByDateDebutDesc(articleId, requireSuccursaleId(succursaleId)).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<StockAvailableArticleResponse> getArticlesActifs() {
        return articleRepository.findByActifTrue().stream()
                .map(this::toArticleResponse)
                .toList();
    }

    @Transactional
    public PrixArticleResponse create(PrixArticleCreateRequest request, Long succursaleId, Long agentId) {
        validatePrix(request.getPrixAchat(), request.getPrixVente());
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        Agent agent = findAgent(agentId);
        Article article = articleRepository.findById(request.getArticleId())
                .filter(existing -> Boolean.TRUE.equals(existing.getActif()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Article introuvable ou inactif"));
        Succursale succursale = succursaleRepository.findById(currentSuccursaleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Succursale introuvable"));

        if (prixArticleRepository.existsByArticleIdAndSuccursaleIdAndDateDebut(article.getId(), currentSuccursaleId, request.getDateDebut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un prix existe déjà pour cet article à cette date dans cette succursale.");
        }

        prixArticleRepository.findByArticleIdAndSuccursaleIdAndActifTrue(article.getId(), currentSuccursaleId)
                .ifPresent(existing -> cloturerPourRemplacement(existing, request, agent));

        PrixArticle prix = new PrixArticle();
        prix.setArticle(article);
        prix.setSuccursale(succursale);
        prix.setPrixAchat(request.getPrixAchat());
        prix.setPrixVente(request.getPrixVente());
        prix.setDateDebut(request.getDateDebut());
        prix.setDateFin(null);
        prix.setActif(true);
        prix.setCreatedBy(agent);

        PrixArticle saved = prixArticleRepository.save(prix);
        journalActiviteService.logSuccess(agentId, currentSuccursaleId, "PRIX", "PRIX_CREATE", "PrixArticle", saved.getId(),
                "prix_article", saved.getId(), article.getCodeArticle(), "Création du prix de l'article " + article.getCodeArticle(),
                null, prixAuditData(saved), null);
        return toResponse(saved);
    }

    @Transactional
    public PrixArticleResponse cloturer(Long id, PrixArticleClotureRequest request, Long succursaleId, Long agentId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        PrixArticle prix = prixArticleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prix introuvable"));

        if (prix.getSuccursale() == null || !currentSuccursaleId.equals(prix.getSuccursale().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce prix n'appartient pas à la succursale courante");
        }

        if (!Boolean.TRUE.equals(prix.getActif())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ce prix est déjà clôturé");
        }

        if (request.getDateFin().isBefore(prix.getDateDebut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date fin doit être supérieure ou égale à la date début du prix");
        }

        prix.setActif(false);
        prix.setDateFin(request.getDateFin());
        prix.setClotureAt(LocalDateTime.now());
        prix.setClotureBy(findAgent(agentId));
        prix.setUpdatedBy(findAgent(agentId));
        prix.setMotifCloture(normalizeRequired(request.getMotifCloture()));

        PrixArticle saved = prixArticleRepository.save(prix);
        journalActiviteService.logSuccess(agentId, currentSuccursaleId, "PRIX", "PRIX_CLOTURE", "PrixArticle", saved.getId(),
                "prix_article", saved.getId(), saved.getArticle().getCodeArticle(), "Clôture du prix de l'article " + saved.getArticle().getCodeArticle(),
                null, prixAuditData(saved), Map.of("motifCloture", saved.getMotifCloture()));
        return toResponse(saved);
    }

    private Map<String, Object> prixAuditData(PrixArticle prix) {
        return Map.of(
                "articleCode", prix.getArticle() == null ? "" : prix.getArticle().getCodeArticle(),
                "prixAchat", prix.getPrixAchat(),
                "prixVente", prix.getPrixVente(),
                "dateDebut", prix.getDateDebut(),
                "dateFin", prix.getDateFin() == null ? "" : prix.getDateFin(),
                "actif", prix.getActif()
        );
    }

    private void cloturerPourRemplacement(PrixArticle existing, PrixArticleCreateRequest request, Agent agent) {
        if (!request.getDateDebut().isAfter(existing.getDateDebut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date de début du nouveau prix doit être postérieure à celle du prix courant.");
        }

        existing.setActif(false);
        existing.setDateFin(request.getDateDebut().minusDays(1));
        existing.setClotureAt(LocalDateTime.now());
        existing.setClotureBy(agent);
        existing.setUpdatedBy(agent);
        existing.setMotifCloture(MOTIF_REMPLACEMENT);
        prixArticleRepository.saveAndFlush(existing);
    }

    private PrixArticleResponse toResponse(PrixArticle prix) {
        PrixArticleResponse response = new PrixArticleResponse();
        Article article = prix.getArticle();
        Succursale succursale = prix.getSuccursale();
        BigDecimal marge = prix.getPrixVente().subtract(prix.getPrixAchat());

        response.setId(prix.getId());
        response.setPrixAchat(prix.getPrixAchat());
        response.setPrixVente(prix.getPrixVente());
        response.setMarge(marge);
        response.setTauxMarge(calculateTauxMarge(prix.getPrixAchat(), marge));
        response.setDateDebut(prix.getDateDebut());
        response.setDateFin(prix.getDateFin());
        response.setActif(prix.getActif());
        response.setStatut(Boolean.TRUE.equals(prix.getActif()) ? "Courant" : "Clôturé");
        response.setCreatedAt(prix.getCreatedAt());
        response.setUpdatedAt(prix.getUpdatedAt());
        response.setCreatedByNom(formatAgentName(prix.getCreatedBy()));
        response.setUpdatedByNom(formatAgentName(prix.getUpdatedBy()));
        response.setClotureAt(prix.getClotureAt());
        response.setClotureByNom(formatAgentName(prix.getClotureBy()));
        response.setMotifCloture(prix.getMotifCloture());
        response.setVersion(prix.getVersion());

        if (article != null) {
            response.setArticleId(article.getId());
            response.setArticleCode(article.getCodeArticle());
            response.setArticleNom(article.getNom());
            response.setArticleNomAffichage(buildNomAffichage(article));
            response.setArticleMarque(article.getMarque());

            if (article.getCategorie() != null) {
                response.setCategorieLibelle(article.getCategorie().getLibelle());
            }
        }

        if (succursale != null) {
            response.setSuccursaleId(succursale.getId());
            response.setSuccursaleCode(succursale.getCodeSuccursale());
            response.setSuccursaleNom(succursale.getNom());
        }

        return response;
    }

    private StockAvailableArticleResponse toArticleResponse(Article article) {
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

    private void validatePrix(BigDecimal prixAchat, BigDecimal prixVente) {
        if (prixAchat == null || prixVente == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prix d'achat et prix de vente obligatoires");
        }

        if (prixAchat.compareTo(BigDecimal.ZERO) < 0 || prixVente.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les prix doivent être positifs ou égaux à 0");
        }

        if (prixVente.compareTo(prixAchat) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le prix de vente doit être supérieur ou égal au prix d'achat");
        }
    }

    private BigDecimal calculateTauxMarge(BigDecimal prixAchat, BigDecimal marge) {
        if (prixAchat == null || prixAchat.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }

        return marge.multiply(BigDecimal.valueOf(100)).divide(prixAchat, 2, RoundingMode.HALF_UP);
    }

    private Agent findAgent(Long agentId) {
        if (agentId == null) {
            return null;
        }

        return agentRepository.findById(agentId).orElse(null);
    }

    private String formatAgentName(Agent agent) {
        if (agent == null) {
            return null;
        }

        return agent.getPrenom() + " " + agent.getNom();
    }

    private Long requireSuccursaleId(Long succursaleId) {
        if (succursaleId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Aucune succursale sélectionnée dans la session");
        }

        return succursaleId;
    }

    private String normalizeRequired(String value) {
        return value == null ? "" : value.trim();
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
}
