package com.gestion.service;

import com.gestion.dto.request.VenteCancelRequest;
import com.gestion.dto.request.VenteCreateRequest;
import com.gestion.dto.request.VenteLigneRequest;
import com.gestion.dto.request.VenteUpdateRequest;
import com.gestion.dto.request.VenteValidateRequest;
import com.gestion.dto.response.PaiementVenteResponse;
import com.gestion.dto.response.PartenaireResponse;
import com.gestion.dto.response.VenteArticleDisponibleResponse;
import com.gestion.dto.response.VenteLigneResponse;
import com.gestion.dto.response.VenteResponse;
import com.gestion.entity.Agent;
import com.gestion.entity.Article;
import com.gestion.entity.MouvementStock;
import com.gestion.entity.OperationFinanciere;
import com.gestion.entity.PaiementVente;
import com.gestion.entity.Partenaire;
import com.gestion.entity.PrixArticle;
import com.gestion.entity.Stock;
import com.gestion.entity.Succursale;
import com.gestion.entity.UniteMesure;
import com.gestion.entity.Vente;
import com.gestion.entity.VenteLigne;
import com.gestion.repository.AgentRepository;
import com.gestion.repository.MouvementStockRepository;
import com.gestion.repository.OperationFinanciereRepository;
import com.gestion.repository.PaiementVenteRepository;
import com.gestion.repository.PartenaireRepository;
import com.gestion.repository.PrixArticleRepository;
import com.gestion.repository.StockRepository;
import com.gestion.repository.SuccursaleRepository;
import com.gestion.repository.VenteLigneRepository;
import com.gestion.repository.VenteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class VenteService {

    private static final String BROUILLON = "BROUILLON";
    private static final String VALIDEE = "VALIDEE";
    private static final String ANNULEE = "ANNULEE";
    private static final String CREDIT = "CREDIT";
    private static final Set<String> MODES_PAIEMENT = Set.of("ESPECES", "MOBILE_MONEY", "CHEQUE", "VIREMENT", CREDIT);
    private static final Map<String, String> UNITES_DETAIL_AFFICHAGE = Map.of(
            "litre", "L", "kilogramme", "kg", "gramme", "g", "tonne", "t",
            "metre", "m", "centimetre", "cm", "millimetre", "mm", "unite", "unités"
    );

    private final VenteRepository venteRepository;
    private final VenteLigneRepository venteLigneRepository;
    private final PaiementVenteRepository paiementVenteRepository;
    private final OperationFinanciereRepository operationFinanciereRepository;
    private final StockRepository stockRepository;
    private final PrixArticleRepository prixArticleRepository;
    private final MouvementStockRepository mouvementStockRepository;
    private final PartenaireRepository partenaireRepository;
    private final SuccursaleRepository succursaleRepository;
    private final AgentRepository agentRepository;
    private final CodeGeneratorService codeGeneratorService;
    private final JournalActiviteService journalActiviteService;

    public VenteService(VenteRepository venteRepository,
                        VenteLigneRepository venteLigneRepository,
                        PaiementVenteRepository paiementVenteRepository,
                        OperationFinanciereRepository operationFinanciereRepository,
                        StockRepository stockRepository,
                        PrixArticleRepository prixArticleRepository,
                        MouvementStockRepository mouvementStockRepository,
                        PartenaireRepository partenaireRepository,
                        SuccursaleRepository succursaleRepository,
                        AgentRepository agentRepository,
                        CodeGeneratorService codeGeneratorService,
                        JournalActiviteService journalActiviteService) {
        this.venteRepository = venteRepository;
        this.venteLigneRepository = venteLigneRepository;
        this.paiementVenteRepository = paiementVenteRepository;
        this.operationFinanciereRepository = operationFinanciereRepository;
        this.stockRepository = stockRepository;
        this.prixArticleRepository = prixArticleRepository;
        this.mouvementStockRepository = mouvementStockRepository;
        this.partenaireRepository = partenaireRepository;
        this.succursaleRepository = succursaleRepository;
        this.agentRepository = agentRepository;
        this.codeGeneratorService = codeGeneratorService;
        this.journalActiviteService = journalActiviteService;
    }

    public List<VenteResponse> list(Long succursaleId) {
        return venteRepository.findBySuccursaleIdOrderByDateVenteDesc(requireSuccursaleId(succursaleId)).stream()
                .map(vente -> toResponse(vente, false))
                .toList();
    }

    public VenteResponse getById(Long id, Long succursaleId) {
        return toResponse(findForCurrentSuccursale(id, succursaleId), true);
    }

    public List<VenteArticleDisponibleResponse> getArticlesDisponibles(Long succursaleId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        return stockRepository.findBySuccursaleId(currentSuccursaleId).stream()
                .filter(stock -> stock.getQuantite() != null && stock.getQuantite().compareTo(BigDecimal.ZERO) > 0)
                .map(stock -> {
                    PrixArticle prix = prixArticleRepository
                            .findByArticleIdAndSuccursaleIdAndActifTrue(stock.getArticle().getId(), currentSuccursaleId)
                            .orElse(null);
                    if (prix == null) {
                        return null;
                    }
                    return toArticleDisponibleResponse(stock, prix);
                })
                .filter(response -> response != null)
                .toList();
    }

    public List<PartenaireResponse> getClients() {
        return partenaireRepository.findByTypePartenaireAndActifTrueOrderByNomAsc("CLIENT").stream()
                .map(this::toPartenaireResponse)
                .toList();
    }

    @Transactional
    public VenteResponse create(VenteCreateRequest request, Long succursaleId, Long agentId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        Agent agent = requireAgent(agentId);
        Vente vente = new Vente();
        vente.setCodeVente(codeGeneratorService.generateCode("VENTE"));
        vente.setSuccursale(requireSuccursale(currentSuccursaleId));
        vente.setAgent(agent);
        vente.setDateVente(LocalDateTime.now());
        vente.setStatut(BROUILLON);
        applyHeaderAndTotals(vente, request, currentSuccursaleId);
        Vente saved = venteRepository.save(vente);
        saveLignes(saved, request.getLignes(), currentSuccursaleId);
        journalActiviteService.logSuccess(agentId, currentSuccursaleId, "VENTE", "VENTE_CREATE", "Vente", saved.getId(),
                "vente", saved.getId(), saved.getCodeVente(), "Création de la vente " + saved.getCodeVente(),
                null, venteAuditData(saved), Map.of("nombreLignes", request.getLignes().size()));
        return toResponse(saved, true);
    }

    @Transactional
    public VenteResponse updateBrouillon(Long id, VenteUpdateRequest request, Long succursaleId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        Vente vente = findForCurrentSuccursale(id, currentSuccursaleId);
        ensureBrouillon(vente, "Seule une vente brouillon peut être modifiée");
        applyHeaderAndTotals(vente, request, currentSuccursaleId);
        Vente saved = venteRepository.save(vente);
        venteLigneRepository.deleteByVenteId(saved.getId());
        saveLignes(saved, request.getLignes(), currentSuccursaleId);
        return toResponse(saved, true);
    }

    @Transactional
    public VenteResponse validate(Long id, VenteValidateRequest request, Long succursaleId, Long agentId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        Vente vente = findForCurrentSuccursale(id, currentSuccursaleId);
        ensureBrouillon(vente, "Seule une vente brouillon peut être validée");
        Agent agent = requireAgent(agentId);

        String modePaiement = normalizeModePaiement(request.getModePaiement() == null ? vente.getModePaiement() : request.getModePaiement());
        BigDecimal montantPaye = amount(request.getMontantPaye() == null ? vente.getMontantPaye() : request.getMontantPaye());
        validatePaiementRules(modePaiement, montantPaye, vente.getMontantTotal(), vente.getPartenaire());

        LocalDateTime now = LocalDateTime.now();
        List<VenteLigne> lignes = venteLigneRepository.findByVenteIdOrderByIdAsc(id);
        if (lignes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez ajouter au moins un article");
        }

        for (VenteLigne ligne : lignes) {
            Stock stock = stockRepository.findByArticleIdAndSuccursaleId(ligne.getArticle().getId(), currentSuccursaleId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock introuvable pour l'article " + buildNomAffichage(ligne.getArticle())));
            if (stock.getQuantite().compareTo(ligne.getQuantite()) < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock insuffisant pour l'article " + buildNomAffichage(ligne.getArticle()));
            }
            stock.setQuantite(stock.getQuantite().subtract(ligne.getQuantite()));
            stockRepository.save(stock);
            ligne.setStock(stock);

            MouvementStock mouvement = new MouvementStock();
            mouvement.setStock(stock);
            mouvement.setAgent(agent);
            mouvement.setTypeMouvement("SORTIE");
            mouvement.setQuantite(ligne.getQuantite());
            mouvement.setSigneEcart(ligne.getQuantite().negate());
            mouvement.setDateMouvement(now);
            mouvement.setReference(vente.getCodeVente());
            mouvement.setCommentaire("Vente " + vente.getCodeVente());
            mouvementStockRepository.save(mouvement);
        }

        vente.setModePaiement(modePaiement);
        vente.setMontantPaye(montantPaye);
        vente.setMontantRestant(vente.getMontantTotal().subtract(montantPaye).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
        vente.setStatut(VALIDEE);
        vente.setValidatedAt(now);
        vente.setValidatedBy(agent);

        if (!CREDIT.equals(modePaiement) && montantPaye.compareTo(BigDecimal.ZERO) > 0) {
            PaiementVente paiement = new PaiementVente();
            paiement.setVente(vente);
            paiement.setModePaiement(modePaiement);
            paiement.setMontant(montantPaye);
            paiement.setReferencePaiement(normalizeOptional(request.getReferencePaiement()));
            paiement.setDatePaiement(now);
            paiement.setAgent(agent);
            paiement.setCommentaire(normalizeOptional(request.getCommentairePaiement()));
            paiementVenteRepository.save(paiement);
        }

        OperationFinanciere operation = new OperationFinanciere();
        operation.setSuccursale(vente.getSuccursale());
        operation.setPartenaire(vente.getPartenaire());
        operation.setAgent(agent);
        operation.setTypeOperation(vente.getMontantRestant().compareTo(BigDecimal.ZERO) > 0 ? "CREDIT" : "VENTE");
        operation.setMontant(vente.getMontantTotal());
        operation.setSolde(vente.getMontantRestant());
        operation.setDateOperation(LocalDate.now());
        operation.setStatut(vente.getMontantRestant().compareTo(BigDecimal.ZERO) == 0 ? "PAYE" : "EN_COURS");
        operation.setReference(vente.getCodeVente());
        operationFinanciereRepository.save(operation);

        Vente saved = venteRepository.save(vente);
        journalActiviteService.logSuccess(agentId, currentSuccursaleId, "VENTE", "VENTE_VALIDATE", "Vente", saved.getId(),
                "vente", saved.getId(), saved.getCodeVente(), "Validation de la vente " + saved.getCodeVente(),
                null, venteAuditData(saved), Map.of("nombreLignes", venteLigneRepository.findByVenteIdOrderByIdAsc(saved.getId()).size()));
        return toResponse(saved, true);
    }

    @Transactional
    public VenteResponse cancel(Long id, VenteCancelRequest request, Long succursaleId) {
        Vente vente = findForCurrentSuccursale(id, succursaleId);
        ensureBrouillon(vente, "Seule une vente brouillon peut être annulée");
        vente.setStatut(ANNULEE);
        String commentaireAnnulation = normalizeOptional(request == null ? null : request.getCommentaire());
        if (commentaireAnnulation != null) {
            String current = normalizeOptional(vente.getCommentaire());
            vente.setCommentaire(current == null ? commentaireAnnulation : current + " | Annulation : " + commentaireAnnulation);
        }
        Vente saved = venteRepository.save(vente);
        Long currentSuccursaleId = vente.getSuccursale() == null ? succursaleId : vente.getSuccursale().getId();
        journalActiviteService.logSuccess(null, currentSuccursaleId, "VENTE", "VENTE_CANCEL", "Vente", saved.getId(),
                "vente", saved.getId(), saved.getCodeVente(), "Annulation de la vente " + saved.getCodeVente(),
                null, venteAuditData(saved), Map.of("commentaire", commentaireAnnulation == null ? "" : commentaireAnnulation));
        return toResponse(saved, true);
    }

    private Map<String, Object> venteAuditData(Vente vente) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("codeVente", vente.getCodeVente());
        data.put("montantTotal", vente.getMontantTotal());
        data.put("montantPaye", vente.getMontantPaye());
        data.put("montantRestant", vente.getMontantRestant());
        data.put("statut", vente.getStatut());
        return data;
    }

    private void applyHeaderAndTotals(Vente vente, VenteCreateRequest request, Long succursaleId) {
        if (request.getLignes() == null || request.getLignes().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez ajouter au moins un article");
        }
        String modePaiement = normalizeModePaiement(request.getModePaiement());
        BigDecimal montantPaye = amount(request.getMontantPaye());
        BigDecimal remise = amount(request.getRemise());
        Partenaire partenaire = findClientIfProvided(request.getPartenaireId(), modePaiement);
        CalculVente calcul = calculate(request.getLignes(), remise, succursaleId);
        validatePaiementRules(modePaiement, montantPaye, calcul.montantTotal(), partenaire);

        vente.setPartenaire(partenaire);
        vente.setModePaiement(modePaiement);
        vente.setMontantTotal(calcul.montantTotal());
        vente.setMontantPaye(montantPaye);
        vente.setMontantRestant(calcul.montantTotal().subtract(montantPaye).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
        vente.setRemise(remise);
        vente.setCommentaire(normalizeOptional(request.getCommentaire()));
    }

    private void saveLignes(Vente vente, List<VenteLigneRequest> lignesRequest, Long succursaleId) {
        List<VenteLigne> lignes = new ArrayList<>();
        Set<Long> articleIds = new HashSet<>();
        for (VenteLigneRequest request : lignesRequest) {
            if (!articleIds.add(request.getArticleId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un article ne peut apparaître qu'une seule fois dans la vente");
            }
            Stock stock = findStockForSale(request.getArticleId(), succursaleId, request.getQuantite());
            PrixArticle prix = prixArticleRepository.findByArticleIdAndSuccursaleIdAndActifTrue(request.getArticleId(), succursaleId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aucun prix courant trouvé pour cet article"));
            BigDecimal remiseLigne = amount(request.getRemiseLigne());
            BigDecimal montantLigne = request.getQuantite().multiply(prix.getPrixVente()).subtract(remiseLigne).setScale(2, RoundingMode.HALF_UP);
            if (montantLigne.compareTo(BigDecimal.ZERO) < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La remise ligne ne peut pas dépasser le montant de la ligne");
            }

            VenteLigne ligne = new VenteLigne();
            ligne.setVente(vente);
            ligne.setArticle(stock.getArticle());
            ligne.setStock(stock);
            ligne.setQuantite(request.getQuantite());
            ligne.setPrixUnitaire(prix.getPrixVente());
            ligne.setRemiseLigne(remiseLigne);
            ligne.setMontantLigne(montantLigne);
            ligne.setCommentaire(normalizeOptional(request.getCommentaire()));
            lignes.add(ligne);
        }
        venteLigneRepository.saveAll(lignes);
    }

    private CalculVente calculate(List<VenteLigneRequest> lignes, BigDecimal remise, Long succursaleId) {
        Set<Long> articleIds = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for (VenteLigneRequest ligne : lignes) {
            if (ligne.getArticleId() == null || ligne.getQuantite() == null || ligne.getQuantite().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantité invalide");
            }
            if (!articleIds.add(ligne.getArticleId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un article ne peut apparaître qu'une seule fois dans la vente");
            }
            findStockForSale(ligne.getArticleId(), succursaleId, ligne.getQuantite());
            PrixArticle prix = prixArticleRepository.findByArticleIdAndSuccursaleIdAndActifTrue(ligne.getArticleId(), succursaleId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aucun prix courant trouvé pour cet article"));
            BigDecimal remiseLigne = amount(ligne.getRemiseLigne());
            BigDecimal montantLigne = ligne.getQuantite().multiply(prix.getPrixVente()).subtract(remiseLigne).setScale(2, RoundingMode.HALF_UP);
            if (montantLigne.compareTo(BigDecimal.ZERO) < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La remise ligne ne peut pas dépasser le montant de la ligne");
            }
            total = total.add(montantLigne);
        }
        BigDecimal montantTotal = total.subtract(remise).setScale(2, RoundingMode.HALF_UP);
        if (montantTotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La remise globale ne peut pas dépasser le total");
        }
        return new CalculVente(montantTotal);
    }

    private Stock findStockForSale(Long articleId, Long succursaleId, BigDecimal quantite) {
        Stock stock = stockRepository.findByArticleIdAndSuccursaleId(articleId, succursaleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock introuvable pour cet article"));
        if (stock.getQuantite().compareTo(quantite) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock insuffisant");
        }
        return stock;
    }

    private void validatePaiementRules(String modePaiement, BigDecimal montantPaye, BigDecimal montantTotal, Partenaire partenaire) {
        if (CREDIT.equals(modePaiement)) {
            if (partenaire == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez sélectionner un client pour une vente à crédit");
            }
            if (montantPaye.compareTo(montantTotal) > 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le montant payé ne peut pas dépasser le montant total");
            }
            return;
        }
        if (montantPaye.compareTo(montantTotal) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le montant payé doit couvrir le montant total");
        }
    }

    private Partenaire findClientIfProvided(Long partenaireId, String modePaiement) {
        if (partenaireId == null) {
            return null;
        }
        return partenaireRepository.findByIdAndTypePartenaireAndActifTrue(partenaireId, "CLIENT")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client introuvable ou inactif"));
    }

    private String normalizeModePaiement(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mode de paiement obligatoire");
        }
        String mode = value.trim().toUpperCase(Locale.ROOT);
        if (!MODES_PAIEMENT.contains(mode)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mode de paiement invalide");
        }
        return mode;
    }

    private Vente findForCurrentSuccursale(Long id, Long succursaleId) {
        return venteRepository.findByIdAndSuccursaleId(id, requireSuccursaleId(succursaleId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vente introuvable"));
    }

    private void ensureBrouillon(Vente vente, String message) {
        if (!BROUILLON.equals(vente.getStatut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private Succursale requireSuccursale(Long succursaleId) {
        return succursaleRepository.findById(succursaleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Succursale introuvable"));
    }

    private Agent requireAgent(Long agentId) {
        if (agentId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Agent connecté introuvable");
        return agentRepository.findById(agentId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Agent connecté introuvable"));
    }

    private Long requireSuccursaleId(Long succursaleId) {
        if (succursaleId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Aucune succursale sélectionnée dans la session");
        return succursaleId;
    }

    private BigDecimal amount(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }

    private VenteResponse toResponse(Vente vente, boolean includeDetails) {
        VenteResponse response = new VenteResponse();
        response.setId(vente.getId());
        response.setCodeVente(vente.getCodeVente());
        response.setDateVente(vente.getDateVente());
        response.setStatut(vente.getStatut());
        response.setStatutLibelle(formatStatut(vente.getStatut()));
        response.setModePaiement(vente.getModePaiement());
        response.setModePaiementLibelle(formatModePaiement(vente.getModePaiement()));
        response.setMontantTotal(vente.getMontantTotal());
        response.setMontantPaye(vente.getMontantPaye());
        response.setMontantRestant(vente.getMontantRestant());
        response.setRemise(vente.getRemise());
        response.setCommentaire(vente.getCommentaire());
        response.setValidatedAt(vente.getValidatedAt());
        response.setValidatedByNom(formatAgentName(vente.getValidatedBy()));
        response.setTotalLignes(venteLigneRepository.countByVenteId(vente.getId()));
        response.setVersion(vente.getVersion());
        if (vente.getSuccursale() != null) {
            response.setSuccursaleId(vente.getSuccursale().getId());
            response.setSuccursaleCode(vente.getSuccursale().getCodeSuccursale());
            response.setSuccursaleNom(vente.getSuccursale().getNom());
        }
        if (vente.getAgent() != null) {
            response.setAgentId(vente.getAgent().getId());
            response.setAgentNom(vente.getAgent().getNom());
            response.setAgentPrenom(vente.getAgent().getPrenom());
        }
        if (vente.getPartenaire() != null) {
            response.setPartenaireId(vente.getPartenaire().getId());
            response.setPartenaireCode(vente.getPartenaire().getCodePartenaire());
            response.setPartenaireNom(vente.getPartenaire().getNom());
        }
        if (includeDetails) {
            response.setLignes(venteLigneRepository.findByVenteIdOrderByIdAsc(vente.getId()).stream().map(this::toLigneResponse).toList());
            response.setPaiements(paiementVenteRepository.findByVenteIdOrderByDatePaiementAsc(vente.getId()).stream().map(this::toPaiementResponse).toList());
        }
        return response;
    }

    private VenteLigneResponse toLigneResponse(VenteLigne ligne) {
        VenteLigneResponse response = new VenteLigneResponse();
        fillArticleFields(response, ligne.getArticle());
        response.setId(ligne.getId());
        response.setQuantite(ligne.getQuantite());
        response.setPrixUnitaire(ligne.getPrixUnitaire());
        response.setRemiseLigne(ligne.getRemiseLigne());
        response.setMontantLigne(ligne.getMontantLigne());
        response.setStockDisponible(ligne.getStock() == null ? null : ligne.getStock().getQuantite());
        response.setCommentaire(ligne.getCommentaire());
        return response;
    }

    private PaiementVenteResponse toPaiementResponse(PaiementVente paiement) {
        PaiementVenteResponse response = new PaiementVenteResponse();
        response.setId(paiement.getId());
        response.setModePaiement(paiement.getModePaiement());
        response.setModePaiementLibelle(formatModePaiement(paiement.getModePaiement()));
        response.setMontant(paiement.getMontant());
        response.setReferencePaiement(paiement.getReferencePaiement());
        response.setDatePaiement(paiement.getDatePaiement());
        response.setAgentNom(formatAgentName(paiement.getAgent()));
        response.setCommentaire(paiement.getCommentaire());
        return response;
    }

    private PartenaireResponse toPartenaireResponse(Partenaire partenaire) {
        PartenaireResponse response = new PartenaireResponse();
        response.setId(partenaire.getId());
        response.setCodePartenaire(partenaire.getCodePartenaire());
        response.setNom(partenaire.getNom());
        response.setTelephone1(partenaire.getTelephone1());
        response.setTelephone2(partenaire.getTelephone2());
        response.setEmail(partenaire.getEmail());
        response.setIfu(partenaire.getIfu());
        response.setRccm(partenaire.getRccm());
        response.setAdresse(partenaire.getAdresse());
        response.setTypePartenaire(partenaire.getTypePartenaire());
        response.setTypePartenaireLibelle("Client");
        response.setActif(partenaire.getActif());
        response.setCreatedAt(partenaire.getCreatedAt());
        response.setUpdatedAt(partenaire.getUpdatedAt());
        return response;
    }

    private VenteArticleDisponibleResponse toArticleDisponibleResponse(Stock stock, PrixArticle prix) {
        VenteArticleDisponibleResponse response = new VenteArticleDisponibleResponse();
        Article article = stock.getArticle();
        response.setArticleId(article.getId());
        response.setArticleCode(article.getCodeArticle());
        response.setArticleNom(article.getNom());
        response.setArticleNomAffichage(buildNomAffichage(article));
        response.setMarque(article.getMarque());
        if (article.getCategorie() != null) response.setCategorieLibelle(article.getCategorie().getLibelle());
        if (article.getUniteStock() != null) response.setUniteStockLibelle(article.getUniteStock().getLibelle());
        if (article.getUniteDetail() != null) response.setUniteDetailLibelle(article.getUniteDetail().getLibelle());
        response.setQuantiteParUnite(article.getQuantiteParUnite());
        response.setStockDisponible(stock.getQuantite());
        response.setPrixVente(prix.getPrixVente());
        return response;
    }

    private void fillArticleFields(VenteLigneResponse response, Article article) {
        response.setArticleId(article.getId());
        response.setArticleCode(article.getCodeArticle());
        response.setArticleNom(article.getNom());
        response.setArticleNomAffichage(buildNomAffichage(article));
        response.setMarque(article.getMarque());
        response.setQuantiteParUnite(article.getQuantiteParUnite());
        if (article.getCategorie() != null) response.setCategorieLibelle(article.getCategorie().getLibelle());
        if (article.getUniteStock() != null) response.setUniteStockLibelle(article.getUniteStock().getLibelle());
        if (article.getUniteDetail() != null) response.setUniteDetailLibelle(article.getUniteDetail().getLibelle());
    }

    private String formatStatut(String statut) {
        if (BROUILLON.equals(statut)) return "Brouillon";
        if (VALIDEE.equals(statut)) return "Validée";
        if (ANNULEE.equals(statut)) return "Annulée";
        return statut;
    }

    private String formatModePaiement(String mode) {
        if ("ESPECES".equals(mode)) return "Espèces";
        if ("MOBILE_MONEY".equals(mode)) return "Mobile money";
        if ("CHEQUE".equals(mode)) return "Chèque";
        if ("VIREMENT".equals(mode)) return "Virement";
        if (CREDIT.equals(mode)) return "Crédit";
        return mode;
    }

    private String formatAgentName(Agent agent) {
        return agent == null ? null : agent.getPrenom() + " " + agent.getNom();
    }

    private String normalizeOptional(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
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

    private record CalculVente(BigDecimal montantTotal) {}
}
