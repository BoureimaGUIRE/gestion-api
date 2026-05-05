package com.gestion.service;

import com.gestion.dto.response.StockReportPageResponse;
import com.gestion.dto.response.StockReportResponse;
import com.gestion.entity.Article;
import com.gestion.entity.PrixArticle;
import com.gestion.entity.Stock;
import com.gestion.repository.PrixArticleRepository;
import com.gestion.repository.StockRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class ReportService {

    private static final String STATUT_TOUS = "TOUS";
    private static final String STATUT_NORMAL = "NORMAL";
    private static final String STATUT_ALERTE = "ALERTE";
    private static final String STATUT_RUPTURE = "RUPTURE";

    private final StockRepository stockRepository;
    private final PrixArticleRepository prixArticleRepository;

    public ReportService(StockRepository stockRepository, PrixArticleRepository prixArticleRepository) {
        this.stockRepository = stockRepository;
        this.prixArticleRepository = prixArticleRepository;
    }

    @Transactional(readOnly = true)
    public StockReportPageResponse getStockReport(Long succursaleId,
                                                  Long categorieId,
                                                  String articleSearch,
                                                  String statutStock,
                                                  boolean afficherAlertesSeulement) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        String normalizedStatut = normalizeStatut(statutStock);

        List<StockReportResponse> lignes = stockRepository.findReportBySuccursaleId(currentSuccursaleId).stream()
                .filter(stock -> matchesCategorie(stock, categorieId))
                .map(stock -> toStockReportResponse(stock, currentSuccursaleId))
                .filter(ligne -> matchesArticleSearch(ligne, articleSearch))
                .filter(ligne -> matchesStatut(ligne, normalizedStatut))
                .filter(ligne -> matchesAfficherAlertesSeulement(ligne, afficherAlertesSeulement))
                .toList();

        StockReportPageResponse response = new StockReportPageResponse();
        response.setLignes(lignes);
        response.setTotalArticles((long) lignes.size());
        response.setTotalQuantite(sum(lignes.stream().map(StockReportResponse::getQuantite).toList()));
        response.setTotalValeurAchat(sum(lignes.stream().map(StockReportResponse::getValeurStockAchat).toList()));
        response.setTotalValeurVente(sum(lignes.stream().map(StockReportResponse::getValeurStockVente).toList()));
        response.setTotalAlertes(lignes.stream().filter(ligne -> STATUT_ALERTE.equals(ligne.getStatutStock())).count());
        response.setTotalRuptures(lignes.stream().filter(ligne -> STATUT_RUPTURE.equals(ligne.getStatutStock())).count());
        return response;
    }

    private StockReportResponse toStockReportResponse(Stock stock, Long succursaleId) {
        Article article = stock.getArticle();
        PrixArticle prix = article == null ? null : prixArticleRepository
                .findByArticleIdAndSuccursaleIdAndActifTrue(article.getId(), succursaleId)
                .filter(existing -> existing.getDateFin() == null)
                .orElse(null);

        BigDecimal quantite = amount(stock.getQuantite());
        BigDecimal prixAchat = prix == null ? null : prix.getPrixAchat();
        BigDecimal prixVente = prix == null ? null : prix.getPrixVente();

        StockReportResponse response = new StockReportResponse();
        response.setStockId(stock.getId());
        response.setArticleId(article == null ? null : article.getId());
        response.setCodeArticle(article == null ? null : article.getCodeArticle());
        response.setNomArticle(article == null ? null : article.getNom());
        response.setArticleNomAffichage(article == null ? null : articleNomAffichage(article));
        response.setMarque(article == null ? null : article.getMarque());
        response.setCategorie(article == null || article.getCategorie() == null ? null : article.getCategorie().getLibelle());
        response.setCodeBarre(article == null ? null : article.getCodeBarre());
        response.setUniteStock(article == null || article.getUniteStock() == null ? null : article.getUniteStock().getLibelle());
        response.setQuantiteParUnite(article == null ? null : article.getQuantiteParUnite());
        response.setUniteDetail(article == null || article.getUniteDetail() == null ? null : article.getUniteDetail().getLibelle());
        response.setQuantite(quantite);
        response.setSeuilAlerte(amount(stock.getSeuilAlerte()));
        response.setStatutStock(computeStatutStock(quantite, amount(stock.getSeuilAlerte())));
        response.setPrixAchatCourant(prixAchat);
        response.setPrixVenteCourant(prixVente);
        response.setValeurStockAchat(prixAchat == null ? null : quantite.multiply(prixAchat));
        response.setValeurStockVente(prixVente == null ? null : quantite.multiply(prixVente));
        return response;
    }

    private boolean matchesCategorie(Stock stock, Long categorieId) {
        if (categorieId == null) {
            return true;
        }
        Article article = stock.getArticle();
        return article != null
                && article.getCategorie() != null
                && article.getCategorie().getId() != null
                && categorieId.equals(article.getCategorie().getId().longValue());
    }

    private boolean matchesArticleSearch(StockReportResponse item, String articleSearch) {
        if (articleSearch == null || articleSearch.trim().isEmpty()) {
            return true;
        }

        String search = normalize(articleSearch);

        return containsNormalized(item.getCodeArticle(), search)
                || containsNormalized(item.getNomArticle(), search)
                || containsNormalized(item.getArticleNomAffichage(), search)
                || containsNormalized(item.getMarque(), search)
                || containsNormalized(item.getCodeBarre(), search)
                || containsNormalized(item.getCategorie(), search)
                || containsNormalized(item.getUniteStock(), search)
                || containsNormalized(item.getUniteDetail(), search);
    }

    private boolean matchesStatut(StockReportResponse ligne, String statutStock) {
        return STATUT_TOUS.equals(statutStock) || statutStock.equals(ligne.getStatutStock());
    }

    private boolean matchesAfficherAlertesSeulement(StockReportResponse ligne, boolean afficherAlertesSeulement) {
        return !afficherAlertesSeulement
                || STATUT_ALERTE.equals(ligne.getStatutStock())
                || STATUT_RUPTURE.equals(ligne.getStatutStock());
    }

    private String computeStatutStock(BigDecimal quantite, BigDecimal seuilAlerte) {
        if (quantite.compareTo(BigDecimal.ZERO) <= 0) {
            return STATUT_RUPTURE;
        }
        if (seuilAlerte.compareTo(BigDecimal.ZERO) > 0 && quantite.compareTo(seuilAlerte) <= 0) {
            return STATUT_ALERTE;
        }
        return STATUT_NORMAL;
    }

    private String normalizeStatut(String value) {
        if (value == null || value.trim().isEmpty()) {
            return STATUT_TOUS;
        }
        String statut = value.trim().toUpperCase(Locale.ROOT);
        if (!List.of(STATUT_TOUS, STATUT_NORMAL, STATUT_ALERTE, STATUT_RUPTURE).contains(statut)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut stock invalide");
        }
        return statut;
    }

    private String articleNomAffichage(Article article) {
        if (article == null) {
            return "";
        }
        if (article.getMarque() == null || article.getMarque().trim().isEmpty()) {
            return nullToEmpty(article.getNom());
        }
        return article.getNom() + " - " + article.getMarque();
    }

    private boolean containsNormalized(String value, String search) {
        if (value == null) {
            return false;
        }
        return normalize(value).contains(search);
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private BigDecimal amount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal sum(List<BigDecimal> values) {
        return values.stream()
                .filter(value -> value != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Long requireSuccursaleId(Long succursaleId) {
        if (succursaleId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aucune succursale sélectionnée dans la session");
        }
        return succursaleId;
    }
}
