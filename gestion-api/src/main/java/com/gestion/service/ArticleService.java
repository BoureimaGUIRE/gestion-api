package com.gestion.service;

import com.gestion.dto.request.ArticleCreateRequest;
import com.gestion.dto.request.ArticleUpdateRequest;
import com.gestion.dto.response.ArticleResponse;
import com.gestion.entity.Article;
import com.gestion.entity.Categorie;
import com.gestion.entity.DimensionArticle;
import com.gestion.entity.UniteMesure;
import com.gestion.repository.ArticleRepository;
import com.gestion.repository.CategorieRepository;
import com.gestion.repository.UniteMesureRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final CategorieRepository categorieRepository;
    private final UniteMesureRepository uniteMesureRepository;
    private final CodeGeneratorService codeGeneratorService;
    private final JournalActiviteService journalActiviteService;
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

    public ArticleService(ArticleRepository articleRepository,
                          CategorieRepository categorieRepository,
                          UniteMesureRepository uniteMesureRepository,
                          CodeGeneratorService codeGeneratorService,
                          JournalActiviteService journalActiviteService) {
        this.articleRepository = articleRepository;
        this.categorieRepository = categorieRepository;
        this.uniteMesureRepository = uniteMesureRepository;
        this.codeGeneratorService = codeGeneratorService;
        this.journalActiviteService = journalActiviteService;
    }

    public List<ArticleResponse> getAll(boolean includeInactive) {
        List<Article> articles = includeInactive
                ? articleRepository.findAll()
                : articleRepository.findByActifTrue();

        return articles.stream()
                .map(this::toResponse)
                .toList();
    }

    public ArticleResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public ArticleResponse create(ArticleCreateRequest request) {
        String codeArticle = codeGeneratorService.generateCode("ARTICLE");
        String codeBarre = normalizeOptional(request.getCodeBarre());

        ensureCodeArticleUnique(codeArticle, null);
        ensureCodeBarreUnique(codeBarre, null);
        validateDimensionUnits(request);

        Article article = new Article();
        article.setCodeArticle(codeArticle);
        article.setCodeBarre(codeBarre);
        article.setNom(normalizeRequired(request.getNom()));
        article.setMarque(normalizeOptional(request.getMarque()));
        article.setCategorie(findActiveCategorie(request.getCategorieId()));
        article.setUniteStock(findActiveUniteMesure(request.getUniteStockId()));
        article.setUniteDetail(findActiveUniteMesure(request.getUniteDetailId()));
        article.setQuantiteParUnite(request.getQuantiteParUnite());
        article.setDimensionArticle(buildDimensionArticle(request, null));
        article.setActif(true);

        Article saved = articleRepository.save(article);
        journalActiviteService.logSuccess(null, null, "ARTICLE", "ARTICLE_CREATE", "Article", saved.getId(),
                "article", saved.getId(), saved.getCodeArticle(), "Création de l'article " + saved.getCodeArticle(),
                null, articleAuditData(saved), null);
        return toResponse(saved);
    }

    public ArticleResponse update(Long id, ArticleUpdateRequest request) {
        Article article = findById(id);
        String codeArticle = normalizeRequired(request.getCodeArticle());
        String codeBarre = normalizeOptional(request.getCodeBarre());

        ensureCodeArticleUnique(codeArticle, id);
        ensureCodeBarreUnique(codeBarre, id);
        validateDimensionUnits(request);

        article.setCodeArticle(codeArticle);
        article.setCodeBarre(codeBarre);
        article.setNom(normalizeRequired(request.getNom()));
        article.setMarque(normalizeOptional(request.getMarque()));
        article.setCategorie(findActiveCategorie(request.getCategorieId()));
        article.setUniteStock(findActiveUniteMesure(request.getUniteStockId()));
        article.setUniteDetail(findActiveUniteMesure(request.getUniteDetailId()));
        article.setQuantiteParUnite(request.getQuantiteParUnite());
        article.setDimensionArticle(buildDimensionArticle(request, article.getDimensionArticle()));

        if (request.getActif() != null) {
            article.setActif(request.getActif());
        }

        Article saved = articleRepository.save(article);
        journalActiviteService.logSuccess(null, null, "ARTICLE", "ARTICLE_UPDATE", "Article", saved.getId(),
                "article", saved.getId(), saved.getCodeArticle(), "Mise à jour de l'article " + saved.getCodeArticle(),
                null, articleAuditData(saved), null);
        return toResponse(saved);
    }

    public void delete(Long id) {
        Article article = findById(id);
        article.setActif(false);
        Article saved = articleRepository.save(article);
        journalActiviteService.logSuccess(null, null, "ARTICLE", "ARTICLE_DELETE", "Article", saved.getId(),
                "article", saved.getId(), saved.getCodeArticle(), "Suppression logique de l'article " + saved.getCodeArticle(),
                articleAuditData(saved), null, null);
    }

    private Map<String, Object> articleAuditData(Article article) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("codeArticle", article.getCodeArticle());
        data.put("nom", article.getNom());
        data.put("marque", article.getMarque());
        data.put("categorie", article.getCategorie() == null ? null : article.getCategorie().getLibelle());
        data.put("actif", article.getActif());
        return data;
    }

    private Article findById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article introuvable"));
    }

    private Categorie findActiveCategorie(Integer categorieId) {
        if (categorieId == null) {
            return null;
        }

        return categorieRepository.findByIdAndActifTrue(categorieId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categorie introuvable ou inactive"));
    }

    private UniteMesure findActiveUniteMesure(Integer uniteMesureId) {
        if (uniteMesureId == null) {
            return null;
        }

        return uniteMesureRepository.findById(uniteMesureId)
                .filter(uniteMesure -> Boolean.TRUE.equals(uniteMesure.getActif()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unite de mesure introuvable ou inactive"));
    }

    private void ensureCodeArticleUnique(String codeArticle, Long currentId) {
        articleRepository.findByCodeArticle(codeArticle)
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Le code article existe deja");
                });
    }

    private void ensureCodeBarreUnique(String codeBarre, Long currentId) {
        if (codeBarre == null) {
            return;
        }

        articleRepository.findByCodeBarre(codeBarre)
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Le code barre existe deja");
                });
    }

    private ArticleResponse toResponse(Article article) {
        ArticleResponse response = new ArticleResponse();
        response.setId(article.getId());
        response.setCodeArticle(article.getCodeArticle());
        response.setCodeBarre(article.getCodeBarre());
        response.setNom(article.getNom());
        response.setNomAffichage(buildNomAffichage(article));
        response.setMarque(article.getMarque());
        response.setActif(article.getActif());
        response.setCreatedAt(article.getCreatedAt());
        response.setUpdatedAt(article.getUpdatedAt());
        response.setVersion(article.getVersion());

        if (article.getCategorie() != null) {
            response.setCategorieId(article.getCategorie().getId());
            response.setCategorieCode(article.getCategorie().getCode());
            response.setCategorieLibelle(article.getCategorie().getLibelle());
        }

        if (article.getUniteStock() != null) {
            response.setUniteStockId(article.getUniteStock().getId());
            response.setUniteStockCode(article.getUniteStock().getCode());
            response.setUniteStockLibelle(article.getUniteStock().getLibelle());
        }

        if (article.getUniteDetail() != null) {
            response.setUniteDetailId(article.getUniteDetail().getId());
            response.setUniteDetailCode(article.getUniteDetail().getCode());
            response.setUniteDetailLibelle(article.getUniteDetail().getLibelle());
        }

        response.setQuantiteParUnite(article.getQuantiteParUnite());

        if (article.getDimensionArticle() != null) {
            DimensionArticle dimension = article.getDimensionArticle();
            response.setPoids(dimension.getPoids());
            response.setUnitePoids(dimension.getUnitePoids());
            response.setLongueur(dimension.getLongueur());
            response.setLargeur(dimension.getLargeur());
            response.setHauteur(dimension.getHauteur());
            response.setEpaisseur(dimension.getEpaisseur());
            response.setUniteDimension(dimension.getUniteDimension());
        }

        return response;
    }

    private DimensionArticle buildDimensionArticle(ArticleCreateRequest request, DimensionArticle currentDimension) {
        if (!hasDimensionValue(
                request.getPoids(),
                request.getLongueur(),
                request.getLargeur(),
                request.getHauteur(),
                request.getEpaisseur())) {
            return null;
        }

        DimensionArticle dimension = currentDimension == null ? new DimensionArticle() : currentDimension;
        dimension.setPoids(request.getPoids());
        dimension.setUnitePoids(normalizeOptional(request.getUnitePoids()));
        dimension.setLongueur(request.getLongueur());
        dimension.setLargeur(request.getLargeur());
        dimension.setHauteur(request.getHauteur());
        dimension.setEpaisseur(request.getEpaisseur());
        dimension.setUniteDimension(normalizeOptional(request.getUniteDimension()));
        return dimension;
    }

    private DimensionArticle buildDimensionArticle(ArticleUpdateRequest request, DimensionArticle currentDimension) {
        if (!hasDimensionValue(
                request.getPoids(),
                request.getLongueur(),
                request.getLargeur(),
                request.getHauteur(),
                request.getEpaisseur())) {
            return null;
        }

        DimensionArticle dimension = currentDimension == null ? new DimensionArticle() : currentDimension;
        dimension.setPoids(request.getPoids());
        dimension.setUnitePoids(normalizeOptional(request.getUnitePoids()));
        dimension.setLongueur(request.getLongueur());
        dimension.setLargeur(request.getLargeur());
        dimension.setHauteur(request.getHauteur());
        dimension.setEpaisseur(request.getEpaisseur());
        dimension.setUniteDimension(normalizeOptional(request.getUniteDimension()));
        return dimension;
    }

    private boolean hasDimensionValue(BigDecimal poids,
                                      BigDecimal longueur,
                                      BigDecimal largeur,
                                      BigDecimal hauteur,
                                      BigDecimal epaisseur) {
        return poids != null
                || longueur != null
                || largeur != null
                || hauteur != null
                || epaisseur != null;
    }

    private void validateDimensionUnits(ArticleCreateRequest request) {
        validateDimensionUnits(
                request.getPoids(),
                request.getUnitePoids(),
                request.getLongueur(),
                request.getLargeur(),
                request.getHauteur(),
                request.getEpaisseur(),
                request.getUniteDimension()
        );
    }

    private void validateDimensionUnits(ArticleUpdateRequest request) {
        validateDimensionUnits(
                request.getPoids(),
                request.getUnitePoids(),
                request.getLongueur(),
                request.getLargeur(),
                request.getHauteur(),
                request.getEpaisseur(),
                request.getUniteDimension()
        );
    }

    private void validateDimensionUnits(BigDecimal poids,
                                        String unitePoids,
                                        BigDecimal longueur,
                                        BigDecimal largeur,
                                        BigDecimal hauteur,
                                        BigDecimal epaisseur,
                                        String uniteDimension) {
        if (poids != null && normalizeOptional(unitePoids) == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez sélectionner l’unité du poids");
        }

        if ((longueur != null || largeur != null || hauteur != null || epaisseur != null)
                && normalizeOptional(uniteDimension) == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez sélectionner l’unité de dimension");
        }
    }

    private String normalizeRequired(String value) {
        return value == null ? null : value.trim();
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
                + formatQuantite(article.getQuantiteParUnite())
                + " "
                + uniteDetail;
    }

    private String formatQuantite(BigDecimal quantite) {
        return quantite.stripTrailingZeros().toPlainString();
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
