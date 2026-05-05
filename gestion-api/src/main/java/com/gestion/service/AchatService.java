package com.gestion.service;

import com.gestion.dto.request.AchatCancelRequest;
import com.gestion.dto.request.AchatCreateRequest;
import com.gestion.dto.request.AchatLigneRequest;
import com.gestion.dto.request.AchatUpdateRequest;
import com.gestion.dto.request.AchatValidateRequest;
import com.gestion.dto.response.AchatArticleDisponibleResponse;
import com.gestion.dto.response.AchatLigneResponse;
import com.gestion.dto.response.AchatResponse;
import com.gestion.dto.response.PaiementAchatResponse;
import com.gestion.dto.response.PartenaireResponse;
import com.gestion.entity.Achat;
import com.gestion.entity.AchatLigne;
import com.gestion.entity.Agent;
import com.gestion.entity.Article;
import com.gestion.entity.MouvementStock;
import com.gestion.entity.OperationFinanciere;
import com.gestion.entity.PaiementAchat;
import com.gestion.entity.Partenaire;
import com.gestion.entity.Stock;
import com.gestion.entity.Succursale;
import com.gestion.entity.UniteMesure;
import com.gestion.repository.AchatLigneRepository;
import com.gestion.repository.AchatRepository;
import com.gestion.repository.AgentRepository;
import com.gestion.repository.ArticleRepository;
import com.gestion.repository.MouvementStockRepository;
import com.gestion.repository.OperationFinanciereRepository;
import com.gestion.repository.PaiementAchatRepository;
import com.gestion.repository.PartenaireRepository;
import com.gestion.repository.StockRepository;
import com.gestion.repository.SuccursaleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class AchatService {

    private static final String BROUILLON = "BROUILLON";
    private static final String VALIDEE = "VALIDEE";
    private static final String ANNULEE = "ANNULEE";
    private static final String CREDIT = "CREDIT";
    private static final Set<String> MODES_PAIEMENT = Set.of("ESPECES", "MOBILE_MONEY", "CHEQUE", "VIREMENT", CREDIT);
    private static final Map<String, String> UNITES_DETAIL_AFFICHAGE = Map.of(
            "litre", "L", "kilogramme", "kg", "gramme", "g", "tonne", "t",
            "metre", "m", "centimetre", "cm", "millimetre", "mm", "unite", "unités"
    );

    private final AchatRepository achatRepository;
    private final AchatLigneRepository achatLigneRepository;
    private final PaiementAchatRepository paiementAchatRepository;
    private final OperationFinanciereRepository operationFinanciereRepository;
    private final StockRepository stockRepository;
    private final MouvementStockRepository mouvementStockRepository;
    private final PartenaireRepository partenaireRepository;
    private final ArticleRepository articleRepository;
    private final SuccursaleRepository succursaleRepository;
    private final AgentRepository agentRepository;
    private final CodeGeneratorService codeGeneratorService;
    private final JournalActiviteService journalActiviteService;

    public AchatService(AchatRepository achatRepository,
                        AchatLigneRepository achatLigneRepository,
                        PaiementAchatRepository paiementAchatRepository,
                        OperationFinanciereRepository operationFinanciereRepository,
                        StockRepository stockRepository,
                        MouvementStockRepository mouvementStockRepository,
                        PartenaireRepository partenaireRepository,
                        ArticleRepository articleRepository,
                        SuccursaleRepository succursaleRepository,
                        AgentRepository agentRepository,
                        CodeGeneratorService codeGeneratorService,
                        JournalActiviteService journalActiviteService) {
        this.achatRepository = achatRepository;
        this.achatLigneRepository = achatLigneRepository;
        this.paiementAchatRepository = paiementAchatRepository;
        this.operationFinanciereRepository = operationFinanciereRepository;
        this.stockRepository = stockRepository;
        this.mouvementStockRepository = mouvementStockRepository;
        this.partenaireRepository = partenaireRepository;
        this.articleRepository = articleRepository;
        this.succursaleRepository = succursaleRepository;
        this.agentRepository = agentRepository;
        this.codeGeneratorService = codeGeneratorService;
        this.journalActiviteService = journalActiviteService;
    }

    public List<AchatResponse> list(Long succursaleId) {
        return achatRepository.findBySuccursaleIdOrderByDateAchatDesc(requireSuccursaleId(succursaleId)).stream()
                .map(achat -> toResponse(achat, false))
                .toList();
    }

    public AchatResponse getById(Long id, Long succursaleId) {
        return toResponse(findForCurrentSuccursale(id, succursaleId), true);
    }

    public List<AchatArticleDisponibleResponse> getArticles() {
        return articleRepository.findByActifTrue().stream().map(this::toArticleResponse).toList();
    }

    public List<PartenaireResponse> getFournisseurs() {
        return partenaireRepository.findByTypePartenaireAndActifTrueOrderByNomAsc("FOURNISSEUR").stream()
                .map(this::toPartenaireResponse)
                .toList();
    }

    @Transactional
    public AchatResponse create(AchatCreateRequest request, Long succursaleId, Long agentId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        Achat achat = new Achat();
        achat.setCodeAchat(codeGeneratorService.generateCode("ACHAT"));
        achat.setSuccursale(requireSuccursale(currentSuccursaleId));
        achat.setAgent(requireAgent(agentId));
        achat.setDateAchat(LocalDateTime.now());
        achat.setStatut(BROUILLON);
        applyHeaderAndTotals(achat, request);
        Achat saved = achatRepository.save(achat);
        saveLignes(saved, request.getLignes());
        journalActiviteService.logSuccess(agentId, currentSuccursaleId, "ACHAT", "ACHAT_CREATE", "Achat", saved.getId(),
                "achat", saved.getId(), saved.getCodeAchat(), "Création de l'achat " + saved.getCodeAchat(),
                null, achatAuditData(saved), Map.of("nombreLignes", request.getLignes().size()));
        return toResponse(saved, true);
    }

    @Transactional
    public AchatResponse updateBrouillon(Long id, AchatUpdateRequest request, Long succursaleId) {
        Achat achat = findForCurrentSuccursale(id, succursaleId);
        ensureBrouillon(achat, "Seul un achat brouillon peut être modifié");
        applyHeaderAndTotals(achat, request);
        Achat saved = achatRepository.save(achat);
        achatLigneRepository.deleteByAchatId(saved.getId());
        saveLignes(saved, request.getLignes());
        return toResponse(saved, true);
    }

    @Transactional
    public AchatResponse validate(Long id, AchatValidateRequest request, Long succursaleId, Long agentId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        Achat achat = findForCurrentSuccursale(id, currentSuccursaleId);
        ensureBrouillon(achat, "Seul un achat brouillon peut être validé");
        Agent agent = requireAgent(agentId);
        String modePaiement = normalizeModePaiement(request.getModePaiement() == null ? achat.getModePaiement() : request.getModePaiement());
        BigDecimal montantPaye = amount(request.getMontantPaye() == null ? achat.getMontantPaye() : request.getMontantPaye());
        validatePaiementRules(modePaiement, montantPaye, achat.getMontantTotal());

        LocalDateTime now = LocalDateTime.now();
        List<AchatLigne> lignes = achatLigneRepository.findByAchatIdOrderByIdAsc(id);
        if (lignes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez ajouter au moins un article");
        }

        for (AchatLigne ligne : lignes) {
            Stock stock = stockRepository.findByArticleIdAndSuccursaleId(ligne.getArticle().getId(), currentSuccursaleId)
                    .orElseGet(() -> createStock(ligne.getArticle(), achat.getSuccursale()));
            stock.setQuantite(stock.getQuantite().add(ligne.getQuantite()));
            stockRepository.save(stock);

            MouvementStock mouvement = new MouvementStock();
            mouvement.setStock(stock);
            mouvement.setAgent(agent);
            mouvement.setTypeMouvement("ENTREE");
            mouvement.setQuantite(ligne.getQuantite());
            mouvement.setSigneEcart(ligne.getQuantite());
            mouvement.setDateMouvement(now);
            mouvement.setReference(achat.getCodeAchat());
            mouvement.setCommentaire("Achat " + achat.getCodeAchat());
            mouvementStockRepository.save(mouvement);
        }

        achat.setModePaiement(modePaiement);
        achat.setMontantPaye(montantPaye);
        achat.setMontantRestant(achat.getMontantTotal().subtract(montantPaye).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
        achat.setStatut(VALIDEE);
        achat.setValidatedAt(now);
        achat.setValidatedBy(agent);

        if (!CREDIT.equals(modePaiement) && montantPaye.compareTo(BigDecimal.ZERO) > 0) {
            PaiementAchat paiement = new PaiementAchat();
            paiement.setAchat(achat);
            paiement.setModePaiement(modePaiement);
            paiement.setMontant(montantPaye);
            paiement.setReferencePaiement(normalizeOptional(request.getReferencePaiement()));
            paiement.setDatePaiement(now);
            paiement.setAgent(agent);
            paiement.setCommentaire(normalizeOptional(request.getCommentairePaiement()));
            paiementAchatRepository.save(paiement);
        }

        OperationFinanciere operation = new OperationFinanciere();
        operation.setSuccursale(achat.getSuccursale());
        operation.setPartenaire(achat.getFournisseur());
        operation.setAgent(agent);
        operation.setTypeOperation(achat.getMontantRestant().compareTo(BigDecimal.ZERO) > 0 ? "DETTE" : "DEPENSE");
        operation.setMontant(achat.getMontantTotal());
        operation.setSolde(achat.getMontantRestant());
        operation.setDateOperation(LocalDate.now());
        operation.setStatut(achat.getMontantRestant().compareTo(BigDecimal.ZERO) == 0 ? "PAYE" : "EN_COURS");
        operation.setReference(achat.getCodeAchat());
        operationFinanciereRepository.save(operation);

        Achat saved = achatRepository.save(achat);
        journalActiviteService.logSuccess(agentId, currentSuccursaleId, "ACHAT", "ACHAT_VALIDATE", "Achat", saved.getId(),
                "achat", saved.getId(), saved.getCodeAchat(), "Validation de l'achat " + saved.getCodeAchat(),
                null, achatAuditData(saved), Map.of("nombreLignes", achatLigneRepository.findByAchatIdOrderByIdAsc(saved.getId()).size()));
        return toResponse(saved, true);
    }

    @Transactional
    public AchatResponse cancel(Long id, AchatCancelRequest request, Long succursaleId) {
        Achat achat = findForCurrentSuccursale(id, succursaleId);
        ensureBrouillon(achat, "Seul un achat brouillon peut être annulé");
        achat.setStatut(ANNULEE);
        String commentaireAnnulation = normalizeOptional(request == null ? null : request.getCommentaire());
        if (commentaireAnnulation != null) {
            String current = normalizeOptional(achat.getCommentaire());
            achat.setCommentaire(current == null ? commentaireAnnulation : current + " | Annulation : " + commentaireAnnulation);
        }
        Achat saved = achatRepository.save(achat);
        Long currentSuccursaleId = achat.getSuccursale() == null ? succursaleId : achat.getSuccursale().getId();
        journalActiviteService.logSuccess(null, currentSuccursaleId, "ACHAT", "ACHAT_CANCEL", "Achat", saved.getId(),
                "achat", saved.getId(), saved.getCodeAchat(), "Annulation de l'achat " + saved.getCodeAchat(),
                null, achatAuditData(saved), Map.of("commentaire", commentaireAnnulation == null ? "" : commentaireAnnulation));
        return toResponse(saved, true);
    }

    private Map<String, Object> achatAuditData(Achat achat) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("codeAchat", achat.getCodeAchat());
        data.put("montantTotal", achat.getMontantTotal());
        data.put("montantPaye", achat.getMontantPaye());
        data.put("montantRestant", achat.getMontantRestant());
        data.put("statut", achat.getStatut());
        return data;
    }

    private void applyHeaderAndTotals(Achat achat, AchatCreateRequest request) {
        if (request.getLignes() == null || request.getLignes().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez ajouter au moins un article");
        }
        Partenaire fournisseur = partenaireRepository.findByIdAndTypePartenaireAndActifTrue(request.getFournisseurId(), "FOURNISSEUR")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fournisseur introuvable ou inactif"));
        String modePaiement = normalizeModePaiement(request.getModePaiement());
        BigDecimal montantPaye = amount(request.getMontantPaye());
        BigDecimal remise = amount(request.getRemise());
        BigDecimal total = calculateTotal(request.getLignes(), remise);
        validatePaiementRules(modePaiement, montantPaye, total);

        achat.setFournisseur(fournisseur);
        achat.setModePaiement(modePaiement);
        achat.setMontantTotal(total);
        achat.setMontantPaye(montantPaye);
        achat.setMontantRestant(total.subtract(montantPaye).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
        achat.setRemise(remise);
        achat.setCommentaire(normalizeOptional(request.getCommentaire()));
    }

    private void saveLignes(Achat achat, List<AchatLigneRequest> lignesRequest) {
        Set<Long> articleIds = new HashSet<>();
        List<AchatLigne> lignes = lignesRequest.stream().map(request -> {
            if (!articleIds.add(request.getArticleId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un article ne peut apparaître qu'une seule fois dans l'achat");
            }
            Article article = articleRepository.findById(request.getArticleId())
                    .filter(existing -> Boolean.TRUE.equals(existing.getActif()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Article introuvable ou inactif"));
            BigDecimal remiseLigne = amount(request.getRemiseLigne());
            BigDecimal montantLigne = calculateLineAmount(request.getQuantite(), request.getPrixUnitaire(), remiseLigne);
            AchatLigne ligne = new AchatLigne();
            ligne.setAchat(achat);
            ligne.setArticle(article);
            ligne.setQuantite(request.getQuantite());
            ligne.setPrixUnitaire(amount(request.getPrixUnitaire()));
            ligne.setRemiseLigne(remiseLigne);
            ligne.setMontantLigne(montantLigne);
            ligne.setCommentaire(normalizeOptional(request.getCommentaire()));
            return ligne;
        }).toList();
        achatLigneRepository.saveAll(lignes);
    }

    private BigDecimal calculateTotal(List<AchatLigneRequest> lignes, BigDecimal remise) {
        Set<Long> articleIds = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for (AchatLigneRequest ligne : lignes) {
            if (ligne.getArticleId() == null || ligne.getQuantite() == null || ligne.getQuantite().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantité invalide");
            }
            if (ligne.getPrixUnitaire() == null || ligne.getPrixUnitaire().compareTo(BigDecimal.ZERO) < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prix unitaire invalide");
            }
            if (!articleIds.add(ligne.getArticleId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un article ne peut apparaître qu'une seule fois dans l'achat");
            }
            articleRepository.findById(ligne.getArticleId())
                    .filter(existing -> Boolean.TRUE.equals(existing.getActif()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Article introuvable ou inactif"));
            total = total.add(calculateLineAmount(ligne.getQuantite(), ligne.getPrixUnitaire(), amount(ligne.getRemiseLigne())));
        }
        BigDecimal montantTotal = total.subtract(remise).setScale(2, RoundingMode.HALF_UP);
        if (montantTotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La remise globale ne peut pas dépasser le total");
        }
        return montantTotal;
    }

    private BigDecimal calculateLineAmount(BigDecimal quantite, BigDecimal prixUnitaire, BigDecimal remiseLigne) {
        BigDecimal montant = quantite.multiply(prixUnitaire).subtract(remiseLigne).setScale(2, RoundingMode.HALF_UP);
        if (montant.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une ligne d'achat ne peut pas avoir un montant négatif");
        }
        return montant;
    }

    private void validatePaiementRules(String modePaiement, BigDecimal montantPaye, BigDecimal montantTotal) {
        if (montantPaye.compareTo(montantTotal) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le montant payé ne peut pas dépasser le montant total");
        }
        if (!CREDIT.equals(modePaiement) && montantPaye.compareTo(montantTotal) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le montant payé doit couvrir le montant total");
        }
    }

    private Stock createStock(Article article, Succursale succursale) {
        Stock stock = new Stock();
        stock.setArticle(article);
        stock.setSuccursale(succursale);
        stock.setQuantite(BigDecimal.ZERO);
        stock.setSeuilAlerte(BigDecimal.ZERO);
        return stockRepository.save(stock);
    }

    private Achat findForCurrentSuccursale(Long id, Long succursaleId) {
        return achatRepository.findByIdAndSuccursaleId(id, requireSuccursaleId(succursaleId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Achat introuvable"));
    }

    private void ensureBrouillon(Achat achat, String message) {
        if (!BROUILLON.equals(achat.getStatut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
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

    private AchatResponse toResponse(Achat achat, boolean includeDetails) {
        AchatResponse response = new AchatResponse();
        response.setId(achat.getId());
        response.setCodeAchat(achat.getCodeAchat());
        response.setDateAchat(achat.getDateAchat());
        response.setStatut(achat.getStatut());
        response.setStatutLibelle(formatStatut(achat.getStatut()));
        response.setModePaiement(achat.getModePaiement());
        response.setModePaiementLibelle(formatModePaiement(achat.getModePaiement()));
        response.setMontantTotal(achat.getMontantTotal());
        response.setMontantPaye(achat.getMontantPaye());
        response.setMontantRestant(achat.getMontantRestant());
        response.setRemise(achat.getRemise());
        response.setCommentaire(achat.getCommentaire());
        response.setValidatedAt(achat.getValidatedAt());
        response.setValidatedByNom(formatAgentName(achat.getValidatedBy()));
        response.setTotalLignes(achatLigneRepository.countByAchatId(achat.getId()));
        response.setVersion(achat.getVersion());
        if (achat.getSuccursale() != null) {
            response.setSuccursaleId(achat.getSuccursale().getId());
            response.setSuccursaleCode(achat.getSuccursale().getCodeSuccursale());
            response.setSuccursaleNom(achat.getSuccursale().getNom());
        }
        if (achat.getAgent() != null) {
            response.setAgentId(achat.getAgent().getId());
            response.setAgentNom(achat.getAgent().getNom());
            response.setAgentPrenom(achat.getAgent().getPrenom());
        }
        if (achat.getFournisseur() != null) {
            response.setFournisseurId(achat.getFournisseur().getId());
            response.setFournisseurCode(achat.getFournisseur().getCodePartenaire());
            response.setFournisseurNom(achat.getFournisseur().getNom());
        }
        if (includeDetails) {
            response.setLignes(achatLigneRepository.findByAchatIdOrderByIdAsc(achat.getId()).stream().map(this::toLigneResponse).toList());
            response.setPaiements(paiementAchatRepository.findByAchatIdOrderByDatePaiementAsc(achat.getId()).stream().map(this::toPaiementResponse).toList());
        }
        return response;
    }

    private AchatLigneResponse toLigneResponse(AchatLigne ligne) {
        AchatLigneResponse response = new AchatLigneResponse();
        fillArticleFields(response, ligne.getArticle());
        response.setId(ligne.getId());
        response.setQuantite(ligne.getQuantite());
        response.setPrixUnitaire(ligne.getPrixUnitaire());
        response.setRemiseLigne(ligne.getRemiseLigne());
        response.setMontantLigne(ligne.getMontantLigne());
        response.setCommentaire(ligne.getCommentaire());
        return response;
    }

    private PaiementAchatResponse toPaiementResponse(PaiementAchat paiement) {
        PaiementAchatResponse response = new PaiementAchatResponse();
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

    private AchatArticleDisponibleResponse toArticleResponse(Article article) {
        AchatArticleDisponibleResponse response = new AchatArticleDisponibleResponse();
        response.setArticleId(article.getId());
        response.setArticleCode(article.getCodeArticle());
        response.setArticleNom(article.getNom());
        response.setArticleNomAffichage(buildNomAffichage(article));
        response.setMarque(article.getMarque());
        response.setQuantiteParUnite(article.getQuantiteParUnite());
        if (article.getCategorie() != null) response.setCategorieLibelle(article.getCategorie().getLibelle());
        if (article.getUniteStock() != null) response.setUniteStockLibelle(article.getUniteStock().getLibelle());
        if (article.getUniteDetail() != null) response.setUniteDetailLibelle(article.getUniteDetail().getLibelle());
        return response;
    }

    private PartenaireResponse toPartenaireResponse(Partenaire partenaire) {
        PartenaireResponse response = new PartenaireResponse();
        response.setId(partenaire.getId());
        response.setCodePartenaire(partenaire.getCodePartenaire());
        response.setNom(partenaire.getNom());
        response.setTypePartenaire(partenaire.getTypePartenaire());
        response.setTypePartenaireLibelle("Fournisseur");
        response.setActif(partenaire.getActif());
        return response;
    }

    private void fillArticleFields(AchatLigneResponse response, Article article) {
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
}
