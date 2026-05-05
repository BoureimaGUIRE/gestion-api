package com.gestion.service;

import com.gestion.dto.response.DashboardKpiResponse;
import com.gestion.dto.response.DashboardOperationResponse;
import com.gestion.dto.response.DashboardResponse;
import com.gestion.dto.response.DashboardStockAlertResponse;
import com.gestion.entity.Achat;
import com.gestion.entity.Agent;
import com.gestion.entity.Article;
import com.gestion.entity.MouvementStock;
import com.gestion.entity.Partenaire;
import com.gestion.entity.ReglementOperation;
import com.gestion.entity.Stock;
import com.gestion.entity.Vente;
import com.gestion.repository.AchatRepository;
import com.gestion.repository.InventaireRepository;
import com.gestion.repository.MouvementStockRepository;
import com.gestion.repository.OperationFinanciereRepository;
import com.gestion.repository.ReglementOperationRepository;
import com.gestion.repository.StockRepository;
import com.gestion.repository.TransfertStockRepository;
import com.gestion.repository.VenteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class DashboardService {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Africa/Ouagadougou");

    private final VenteRepository venteRepository;
    private final AchatRepository achatRepository;
    private final ReglementOperationRepository reglementOperationRepository;
    private final OperationFinanciereRepository operationFinanciereRepository;
    private final StockRepository stockRepository;
    private final MouvementStockRepository mouvementStockRepository;
    private final InventaireRepository inventaireRepository;
    private final TransfertStockRepository transfertStockRepository;

    public DashboardService(VenteRepository venteRepository,
                            AchatRepository achatRepository,
                            ReglementOperationRepository reglementOperationRepository,
                            OperationFinanciereRepository operationFinanciereRepository,
                            StockRepository stockRepository,
                            MouvementStockRepository mouvementStockRepository,
                            InventaireRepository inventaireRepository,
                            TransfertStockRepository transfertStockRepository) {
        this.venteRepository = venteRepository;
        this.achatRepository = achatRepository;
        this.reglementOperationRepository = reglementOperationRepository;
        this.operationFinanciereRepository = operationFinanciereRepository;
        this.stockRepository = stockRepository;
        this.mouvementStockRepository = mouvementStockRepository;
        this.inventaireRepository = inventaireRepository;
        this.transfertStockRepository = transfertStockRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long succursaleId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        LocalDate today = LocalDate.now(BUSINESS_ZONE);
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        List<Stock> alertesStock = stockRepository.findAlertesBySuccursaleId(currentSuccursaleId);

        DashboardResponse response = new DashboardResponse();
        response.setKpis(buildKpis(currentSuccursaleId, startOfDay, endOfDay, alertesStock.size()));
        response.setAlertesStock(alertesStock.stream().map(this::toStockAlertResponse).toList());
        response.setDernieresVentes(venteRepository.findTop5BySuccursaleIdOrderByDateVenteDesc(currentSuccursaleId).stream().map(this::toVenteResponse).toList());
        response.setDerniersAchats(achatRepository.findTop5BySuccursaleIdOrderByDateAchatDesc(currentSuccursaleId).stream().map(this::toAchatResponse).toList());
        response.setDerniersReglements(reglementOperationRepository.findTop5BySuccursaleIdOrderByDateReglementDesc(currentSuccursaleId).stream().map(this::toReglementResponse).toList());
        response.setDerniersMouvementsStock(mouvementStockRepository.findTop5ByStockSuccursaleIdOrderByDateMouvementDesc(currentSuccursaleId).stream().map(this::toMouvementResponse).toList());
        return response;
    }

    private DashboardKpiResponse buildKpis(Long succursaleId, LocalDateTime startOfDay, LocalDateTime endOfDay, int nombreAlertesStock) {
        BigDecimal encaissementsReglements = amount(reglementOperationRepository.sumEncaissementsClientJour(succursaleId, startOfDay, endOfDay));
        BigDecimal paiementsComptant = amount(venteRepository.sumPaiementsComptantJour(succursaleId, startOfDay, endOfDay));

        DashboardKpiResponse kpis = new DashboardKpiResponse();
        kpis.setChiffreAffairesJour(amount(venteRepository.sumChiffreAffairesJour(succursaleId, startOfDay, endOfDay)));
        kpis.setNombreVentesJour(venteRepository.countBySuccursaleIdAndStatutAndDateVenteGreaterThanEqualAndDateVenteLessThan(succursaleId, "VALIDEE", startOfDay, endOfDay));
        kpis.setEncaissementsJour(encaissementsReglements.add(paiementsComptant));
        kpis.setCreditsClientsEnCours(amount(operationFinanciereRepository.sumSoldeEnCoursByType(succursaleId, "CREDIT")));
        kpis.setDettesFournisseursEnCours(amount(operationFinanciereRepository.sumSoldeEnCoursByType(succursaleId, "DETTE")));
        kpis.setNombreArticlesStockAlerte((long) nombreAlertesStock);
        kpis.setNombreTransfertsJour(transfertStockRepository.countBySuccursaleSourceIdAndDateTransfertGreaterThanEqualAndDateTransfertLessThan(succursaleId, startOfDay, endOfDay));
        kpis.setNombreInventairesEnCours(inventaireRepository.countBySuccursaleIdAndStatut(succursaleId, "EN_COURS"));
        return kpis;
    }

    private DashboardStockAlertResponse toStockAlertResponse(Stock stock) {
        Article article = stock.getArticle();
        DashboardStockAlertResponse response = new DashboardStockAlertResponse();
        response.setArticleId(article == null ? null : article.getId());
        response.setCodeArticle(article == null ? null : article.getCodeArticle());
        response.setNomArticle(article == null ? null : article.getNom());
        response.setMarque(article == null ? null : article.getMarque());
        response.setCategorie(article == null || article.getCategorie() == null ? null : article.getCategorie().getLibelle());
        response.setQuantite(stock.getQuantite());
        response.setSeuilAlerte(stock.getSeuilAlerte());
        response.setUniteStock(article == null || article.getUniteStock() == null ? null : article.getUniteStock().getLibelle());
        return response;
    }

    private DashboardOperationResponse toVenteResponse(Vente vente) {
        DashboardOperationResponse response = new DashboardOperationResponse();
        response.setDate(vente.getDateVente());
        response.setReference(vente.getCodeVente());
        response.setPartenaireNom(partenaireNom(vente.getPartenaire()));
        response.setMontantTotal(vente.getMontantTotal());
        response.setMontantPaye(vente.getMontantPaye());
        response.setReste(vente.getMontantRestant());
        response.setStatut(vente.getStatut());
        return response;
    }

    private DashboardOperationResponse toAchatResponse(Achat achat) {
        DashboardOperationResponse response = new DashboardOperationResponse();
        response.setDate(achat.getDateAchat());
        response.setReference(achat.getCodeAchat());
        response.setPartenaireNom(partenaireNom(achat.getFournisseur()));
        response.setMontantTotal(achat.getMontantTotal());
        response.setMontantPaye(achat.getMontantPaye());
        response.setReste(achat.getMontantRestant());
        response.setStatut(achat.getStatut());
        return response;
    }

    private DashboardOperationResponse toReglementResponse(ReglementOperation reglement) {
        DashboardOperationResponse response = new DashboardOperationResponse();
        response.setDate(reglement.getDateReglement());
        response.setCodeReglement(reglement.getCodeReglement());
        response.setTypeReglement(reglement.getTypeReglement());
        response.setPartenaireNom(partenaireNom(reglement.getPartenaire()));
        response.setMontant(reglement.getMontant());
        response.setModePaiement(reglement.getModePaiement());
        return response;
    }

    private DashboardOperationResponse toMouvementResponse(MouvementStock mouvement) {
        Stock stock = mouvement.getStock();
        Article article = stock == null ? null : stock.getArticle();
        DashboardOperationResponse response = new DashboardOperationResponse();
        response.setDate(mouvement.getDateMouvement());
        response.setArticle(article == null ? null : article.getNom());
        response.setTypeMouvement(mouvement.getTypeMouvement());
        response.setQuantite(mouvement.getQuantite());
        response.setAgent(agentNom(mouvement.getAgent()));
        response.setReference(mouvement.getReference());
        response.setCommentaire(mouvement.getCommentaire());
        return response;
    }

    private String partenaireNom(Partenaire partenaire) {
        return partenaire == null ? null : partenaire.getNom();
    }

    private String agentNom(Agent agent) {
        if (agent == null) {
            return null;
        }
        return ((agent.getPrenom() == null ? "" : agent.getPrenom()) + " " + (agent.getNom() == null ? "" : agent.getNom())).trim();
    }

    private BigDecimal amount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Long requireSuccursaleId(Long succursaleId) {
        if (succursaleId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aucune succursale sélectionnée dans la session");
        }
        return succursaleId;
    }
}
