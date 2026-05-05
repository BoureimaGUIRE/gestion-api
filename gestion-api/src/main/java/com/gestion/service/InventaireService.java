package com.gestion.service;

import com.gestion.dto.request.InventaireApplyEcartsRequest;
import com.gestion.dto.request.InventaireCreateRequest;
import com.gestion.dto.request.InventaireLigneUpdateRequest;
import com.gestion.dto.request.InventaireValidateRequest;
import com.gestion.dto.response.InventaireImportResultResponse;
import com.gestion.dto.response.InventaireLigneResponse;
import com.gestion.dto.response.InventaireResponse;
import com.gestion.entity.Agent;
import com.gestion.entity.Article;
import com.gestion.entity.Inventaire;
import com.gestion.entity.InventaireLigne;
import com.gestion.entity.MouvementStock;
import com.gestion.entity.Stock;
import com.gestion.entity.Succursale;
import com.gestion.entity.UniteMesure;
import com.gestion.repository.AgentRepository;
import com.gestion.repository.InventaireLigneRepository;
import com.gestion.repository.InventaireRepository;
import com.gestion.repository.MouvementStockRepository;
import com.gestion.repository.StockRepository;
import com.gestion.repository.SuccursaleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class InventaireService {

    private static final String EN_COURS = "EN_COURS";
    private static final String VALIDE = "VALIDE";
    private static final Map<String, String> UNITES_DETAIL_AFFICHAGE = Map.of(
            "litre", "L", "kilogramme", "kg", "gramme", "g", "tonne", "t",
            "metre", "m", "centimetre", "cm", "millimetre", "mm", "unite", "unités"
    );

    private final InventaireRepository inventaireRepository;
    private final InventaireLigneRepository inventaireLigneRepository;
    private final StockRepository stockRepository;
    private final MouvementStockRepository mouvementStockRepository;
    private final SuccursaleRepository succursaleRepository;
    private final AgentRepository agentRepository;
    private final JournalActiviteService journalActiviteService;

    public InventaireService(InventaireRepository inventaireRepository,
                             InventaireLigneRepository inventaireLigneRepository,
                             StockRepository stockRepository,
                             MouvementStockRepository mouvementStockRepository,
                             SuccursaleRepository succursaleRepository,
                             AgentRepository agentRepository,
                             JournalActiviteService journalActiviteService) {
        this.inventaireRepository = inventaireRepository;
        this.inventaireLigneRepository = inventaireLigneRepository;
        this.stockRepository = stockRepository;
        this.mouvementStockRepository = mouvementStockRepository;
        this.succursaleRepository = succursaleRepository;
        this.agentRepository = agentRepository;
        this.journalActiviteService = journalActiviteService;
    }

    public List<InventaireResponse> getAll(Long succursaleId, String statut) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        List<Inventaire> inventaires = normalizeOptional(statut) == null
                ? inventaireRepository.findBySuccursaleIdOrderByDateInventaireDesc(currentSuccursaleId)
                : inventaireRepository.findBySuccursaleIdAndStatutOrderByDateInventaireDesc(currentSuccursaleId, statut.trim());
        return inventaires.stream().map(this::toResponse).toList();
    }

    @Transactional
    public InventaireResponse create(InventaireCreateRequest request, Long succursaleId, Long agentId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        if (inventaireRepository.existsBySuccursaleIdAndStatut(currentSuccursaleId, EN_COURS)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un inventaire en cours existe déjà pour cette succursale");
        }
        if (inventaireRepository.existsBySuccursaleIdAndDateInventaire(currentSuccursaleId, request.getDateInventaire())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un inventaire existe déjà à cette date pour cette succursale");
        }

        List<Stock> stocks = stockRepository.findBySuccursaleId(currentSuccursaleId);
        if (stocks.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aucun stock disponible dans cette succursale");
        }

        Succursale succursale = succursaleRepository.findById(currentSuccursaleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Succursale introuvable"));
        Agent agent = requireAgent(agentId);

        Inventaire inventaire = new Inventaire();
        inventaire.setSuccursale(succursale);
        inventaire.setAgent(agent);
        inventaire.setDateInventaire(request.getDateInventaire());
        inventaire.setStatut(EN_COURS);
        inventaire.setCommentaire(normalizeOptional(request.getCommentaire()));
        inventaire.setEcartsAppliques(false);
        Inventaire savedInventaire = inventaireRepository.save(inventaire);

        List<InventaireLigne> lignes = stocks.stream().map(stock -> {
            InventaireLigne ligne = new InventaireLigne();
            ligne.setInventaire(savedInventaire);
            ligne.setStock(stock);
            ligne.setQuantiteTheorique(stock.getQuantite());
            ligne.setQuantitePhysique(stock.getQuantite());
            ligne.setEcart(BigDecimal.ZERO);
            return ligne;
        }).toList();
        inventaireLigneRepository.saveAll(lignes);
        journalActiviteService.logSuccess(agentId, currentSuccursaleId, "INVENTAIRE", "INVENTAIRE_CREATE", "Inventaire", savedInventaire.getId(),
                "inventaire", savedInventaire.getId(), "INVENTAIRE-" + savedInventaire.getId(), "Création de l'inventaire " + savedInventaire.getId(),
                null, inventaireAuditData(savedInventaire, lignes.size()), null);

        return toResponse(savedInventaire);
    }

    public InventaireResponse getById(Long id, Long succursaleId) {
        return toResponse(findInventaireForSuccursale(id, succursaleId));
    }

    public List<InventaireLigneResponse> getLignes(Long id, Long succursaleId) {
        findInventaireForSuccursale(id, succursaleId);
        return inventaireLigneRepository.findByInventaireIdOrderByStockArticleNomAsc(id).stream()
                .map(this::toLigneResponse)
                .toList();
    }

    @Transactional
    public InventaireLigneResponse updateLigne(Long id, Long ligneId, InventaireLigneUpdateRequest request, Long succursaleId) {
        Inventaire inventaire = findInventaireForSuccursale(id, succursaleId);
        ensureEditable(inventaire);
        InventaireLigne ligne = inventaireLigneRepository.findByIdAndInventaireId(ligneId, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ligne inventaire introuvable"));
        updateQuantitePhysique(ligne, request.getQuantitePhysique());
        return toLigneResponse(inventaireLigneRepository.save(ligne));
    }

    public String exportCsv(Long id, Long succursaleId) {
        Inventaire inventaire = findInventaireForSuccursale(id, succursaleId);
        List<InventaireLigne> lignes = inventaireLigneRepository.findByInventaireIdOrderByStockArticleNomAsc(id);
        StringBuilder csv = new StringBuilder();
        csv.append('\uFEFF');
        csv.append("# Inventaire;").append(inventaire.getId())
                .append(";Date;").append(inventaire.getDateInventaire())
                .append(";Succursale;").append(inventaire.getSuccursale().getId())
                .append(";").append(escapeCsv(inventaire.getSuccursale().getNom())).append("\n");
        csv.append("item;stock_id;code_article;article;marque;categorie;unite_stock;quantite_theorique;quantite_physique\n");
        int item = 1;
        for (InventaireLigne ligne : lignes) {
            Stock stock = ligne.getStock();
            Article article = stock.getArticle();
            csv.append(item++).append(";")
                    .append(stock.getId()).append(";")
                    .append(escapeCsv(article.getCodeArticle())).append(";")
                    .append(escapeCsv(buildNomAffichage(article))).append(";")
                    .append(escapeCsv(article.getMarque())).append(";")
                    .append(escapeCsv(article.getCategorie() == null ? null : article.getCategorie().getLibelle())).append(";")
                    .append(escapeCsv(article.getUniteStock() == null ? null : article.getUniteStock().getLibelle())).append(";")
                    .append(formatDecimal(ligne.getQuantiteTheorique())).append(";")
                    .append(formatDecimal(ligne.getQuantitePhysique())).append("\n");
        }
        return csv.toString();
    }

    @Transactional
    public InventaireImportResultResponse importCsv(Long id, MultipartFile file, Long succursaleId) {
        Inventaire inventaire = findInventaireForSuccursale(id, succursaleId);
        ensureEditable(inventaire);
        InventaireImportResultResponse result = new InventaireImportResultResponse();
        result.setInventaireId(id);
        List<String> erreurs = new ArrayList<>();
        List<Long> lignesModifiees = new ArrayList<>();
        int lignesLues = 0;
        int lignesImportees = 0;
        CsvImportColumns importColumns = CsvImportColumns.oldFormat();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (isCsvHeader(trimmed)) {
                    importColumns = resolveImportColumns(parseCsvLine(line));
                    continue;
                }
                lignesLues++;
                List<String> columns = parseCsvLine(line);
                if (columns.size() <= Math.max(importColumns.stockIdIndex(), importColumns.quantitePhysiqueIndex())) {
                    erreurs.add("Ligne " + lineNumber + " : format invalide");
                    continue;
                }
                try {
                    Long stockId = Long.valueOf(columns.get(importColumns.stockIdIndex()).trim());
                    BigDecimal quantitePhysique = parseDecimal(columns.get(importColumns.quantitePhysiqueIndex()));
                    if (quantitePhysique.compareTo(BigDecimal.ZERO) < 0) {
                        erreurs.add("Ligne " + lineNumber + " : quantité physique négative");
                        continue;
                    }
                    InventaireLigne ligne = inventaireLigneRepository.findByInventaireIdAndStockId(id, stockId)
                            .orElseThrow(() -> new IllegalArgumentException("stock absent de l'inventaire"));
                    updateQuantitePhysique(ligne, quantitePhysique);
                    inventaireLigneRepository.save(ligne);
                    lignesImportees++;
                    lignesModifiees.add(ligne.getId());
                } catch (Exception e) {
                    erreurs.add("Ligne " + lineNumber + " : " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fichier CSV illisible");
        }

        result.setTotalLignesLues(lignesLues);
        result.setTotalLignesImportees(lignesImportees);
        result.setErreurs(erreurs);
        result.setTotalErreurs(erreurs.size());
        result.setLignesModifiees(lignesModifiees);
        result.setTotalEcarts(calculateTotals(id).totalEcarts());
        return result;
    }

    @Transactional
    public InventaireResponse validate(Long id, InventaireValidateRequest request, Long succursaleId, Long agentId) {
        Inventaire inventaire = findInventaireForSuccursale(id, succursaleId);
        if (!EN_COURS.equals(inventaire.getStatut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seul un inventaire en cours peut être validé");
        }
        inventaire.setStatut(VALIDE);
        inventaire.setValidatedAt(LocalDateTime.now());
        inventaire.setValidatedBy(requireAgent(agentId));
        inventaire.setCommentaireValidation(normalizeOptional(request.getCommentaireValidation()));
        Inventaire saved = inventaireRepository.save(inventaire);
        journalActiviteService.logSuccess(agentId, succursaleId, "INVENTAIRE", "INVENTAIRE_VALIDATE", "Inventaire", saved.getId(),
                "inventaire", saved.getId(), "INVENTAIRE-" + saved.getId(), "Validation de l'inventaire " + saved.getId(),
                null, inventaireAuditData(saved, null), Map.of("commentaireValidation", saved.getCommentaireValidation() == null ? "" : saved.getCommentaireValidation()));
        return toResponse(saved);
    }

    @Transactional
    public InventaireResponse applyEcarts(Long id, InventaireApplyEcartsRequest request, Long succursaleId, Long agentId) {
        Inventaire inventaire = findInventaireForSuccursale(id, succursaleId);
        if (!VALIDE.equals(inventaire.getStatut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seul un inventaire validé peut être appliqué au stock");
        }
        if (Boolean.TRUE.equals(inventaire.getEcartsAppliques())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les écarts ont déjà été appliqués");
        }
        Agent agent = requireAgent(agentId);
        String commentaire = normalizeOptional(request.getCommentaireApplicationEcarts());
        LocalDateTime now = LocalDateTime.now();
        List<MouvementStock> mouvements = new ArrayList<>();
        List<Stock> stocksToSave = new ArrayList<>();
        for (InventaireLigne ligne : inventaireLigneRepository.findByInventaireIdOrderByStockArticleNomAsc(id)) {
            BigDecimal ecart = ligne.getEcart() == null ? BigDecimal.ZERO : ligne.getEcart();
            if (ecart.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            Stock stock = ligne.getStock();
            stock.setQuantite(ligne.getQuantitePhysique());
            stocksToSave.add(stock);

            MouvementStock mouvement = new MouvementStock();
            mouvement.setStock(stock);
            mouvement.setAgent(agent);
            mouvement.setTypeMouvement("AJUSTEMENT");
            mouvement.setQuantite(ecart.abs());
            mouvement.setSigneEcart(ecart);
            mouvement.setDateMouvement(now);
            mouvement.setReference("INVENTAIRE-" + inventaire.getId());
            mouvement.setCommentaire(commentaire);
            mouvement.setInventaireId(inventaire.getId());
            mouvements.add(mouvement);
        }
        stockRepository.saveAll(stocksToSave);
        mouvementStockRepository.saveAll(mouvements);
        inventaire.setEcartsAppliques(true);
        inventaire.setEcartsAppliquesAt(now);
        inventaire.setEcartsAppliquesBy(agent);
        inventaire.setCommentaireApplicationEcarts(commentaire);
        Inventaire saved = inventaireRepository.save(inventaire);
        journalActiviteService.logSuccess(agentId, succursaleId, "INVENTAIRE", "INVENTAIRE_APPLY_ECARTS", "Inventaire", saved.getId(),
                "inventaire", saved.getId(), "INVENTAIRE-" + saved.getId(), "Application des écarts de l'inventaire " + saved.getId(),
                null, inventaireAuditData(saved, null), Map.of("commentaireApplicationEcarts", commentaire == null ? "" : commentaire));
        return toResponse(saved);
    }

    private Map<String, Object> inventaireAuditData(Inventaire inventaire, Integer totalLignes) {
        return Map.of(
                "inventaireId", inventaire.getId(),
                "dateInventaire", inventaire.getDateInventaire(),
                "statut", inventaire.getStatut(),
                "succursale", inventaire.getSuccursale() == null ? "" : inventaire.getSuccursale().getNom(),
                "totalLignes", totalLignes == null ? 0 : totalLignes,
                "ecartsAppliques", Boolean.TRUE.equals(inventaire.getEcartsAppliques())
        );
    }

    private Inventaire findInventaireForSuccursale(Long id, Long succursaleId) {
        return inventaireRepository.findByIdAndSuccursaleId(id, requireSuccursaleId(succursaleId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventaire introuvable"));
    }

    private void ensureEditable(Inventaire inventaire) {
        if (!EN_COURS.equals(inventaire.getStatut()) || Boolean.TRUE.equals(inventaire.getEcartsAppliques())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Inventaire non modifiable");
        }
    }

    private void updateQuantitePhysique(InventaireLigne ligne, BigDecimal quantitePhysique) {
        if (quantitePhysique == null || quantitePhysique.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantité physique invalide");
        }
        ligne.setQuantitePhysique(quantitePhysique);
        ligne.setEcart(quantitePhysique.subtract(ligne.getQuantiteTheorique()));
    }

    private InventaireResponse toResponse(Inventaire inventaire) {
        InventaireResponse response = new InventaireResponse();
        response.setId(inventaire.getId());
        response.setDateInventaire(inventaire.getDateInventaire());
        response.setStatut(inventaire.getStatut());
        response.setCommentaire(inventaire.getCommentaire());
        response.setCreatedAt(inventaire.getCreatedAt());
        response.setValidatedAt(inventaire.getValidatedAt());
        response.setValidatedByNom(formatAgentName(inventaire.getValidatedBy()));
        response.setEcartsAppliques(inventaire.getEcartsAppliques());
        response.setEcartsAppliquesAt(inventaire.getEcartsAppliquesAt());
        response.setEcartsAppliquesByNom(formatAgentName(inventaire.getEcartsAppliquesBy()));
        response.setCommentaireValidation(inventaire.getCommentaireValidation());
        response.setCommentaireApplicationEcarts(inventaire.getCommentaireApplicationEcarts());
        response.setVersion(inventaire.getVersion());
        if (inventaire.getSuccursale() != null) {
            response.setSuccursaleId(inventaire.getSuccursale().getId());
            response.setSuccursaleCode(inventaire.getSuccursale().getCodeSuccursale());
            response.setSuccursaleNom(inventaire.getSuccursale().getNom());
        }
        if (inventaire.getAgent() != null) {
            response.setAgentId(inventaire.getAgent().getId());
            response.setAgentNom(inventaire.getAgent().getNom());
            response.setAgentPrenom(inventaire.getAgent().getPrenom());
        }
        Totals totals = calculateTotals(inventaire.getId());
        response.setTotalLignes(totals.totalLignes());
        response.setTotalEcarts(totals.totalEcarts());
        response.setTotalEcartsPositifs(totals.totalEcartsPositifs());
        response.setTotalEcartsNegatifs(totals.totalEcartsNegatifs());
        return response;
    }

    private InventaireLigneResponse toLigneResponse(InventaireLigne ligne) {
        InventaireLigneResponse response = new InventaireLigneResponse();
        Stock stock = ligne.getStock();
        Article article = stock.getArticle();
        response.setId(ligne.getId());
        response.setInventaireId(ligne.getInventaire().getId());
        response.setStockId(stock.getId());
        response.setQuantiteTheorique(ligne.getQuantiteTheorique());
        response.setQuantitePhysique(ligne.getQuantitePhysique());
        response.setEcart(ligne.getEcart());
        response.setVersion(ligne.getVersion());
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

    private Totals calculateTotals(Long inventaireId) {
        List<InventaireLigne> lignes = inventaireLigneRepository.findByInventaireIdOrderByStockArticleNomAsc(inventaireId);
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal positifs = BigDecimal.ZERO;
        BigDecimal negatifs = BigDecimal.ZERO;
        for (InventaireLigne ligne : lignes) {
            BigDecimal ecart = ligne.getEcart() == null ? BigDecimal.ZERO : ligne.getEcart();
            total = total.add(ecart);
            if (ecart.compareTo(BigDecimal.ZERO) > 0) positifs = positifs.add(ecart);
            if (ecart.compareTo(BigDecimal.ZERO) < 0) negatifs = negatifs.add(ecart);
        }
        return new Totals((long) lignes.size(), total, positifs, negatifs);
    }

    private record Totals(Long totalLignes, BigDecimal totalEcarts, BigDecimal totalEcartsPositifs, BigDecimal totalEcartsNegatifs) {}

    private Agent requireAgent(Long agentId) {
        if (agentId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Agent connecté introuvable");
        return agentRepository.findById(agentId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Agent connecté introuvable"));
    }

    private Long requireSuccursaleId(Long succursaleId) {
        if (succursaleId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Aucune succursale sélectionnée dans la session");
        return succursaleId;
    }

    private BigDecimal parseDecimal(String value) {
        return new BigDecimal(value.trim().replace(",", "."));
    }

    private boolean isCsvHeader(String line) {
        String normalized = normalizeHeaderName(line);
        return normalized.startsWith("stock_id;") || normalized.startsWith("item;stock_id;");
    }

    private CsvImportColumns resolveImportColumns(List<String> headerColumns) {
        int stockIdIndex = -1;
        int quantitePhysiqueIndex = -1;
        for (int index = 0; index < headerColumns.size(); index++) {
            String column = normalizeHeaderName(headerColumns.get(index));
            if ("stock_id".equals(column)) {
                stockIdIndex = index;
            }
            if ("quantite_physique".equals(column)) {
                quantitePhysiqueIndex = index;
            }
        }
        if (stockIdIndex < 0 || quantitePhysiqueIndex < 0) {
            return CsvImportColumns.oldFormat();
        }
        return new CsvImportColumns(stockIdIndex, quantitePhysiqueIndex);
    }

    private String normalizeHeaderName(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT).replace("\uFEFF", "");
    }

    private record CsvImportColumns(int stockIdIndex, int quantitePhysiqueIndex) {
        static CsvImportColumns oldFormat() {
            return new CsvImportColumns(0, 7);
        }
    }

    private List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (character == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (character == ';' && !quoted) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(character);
            }
        }
        values.add(current.toString());
        return values;
    }

    private String formatDecimal(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        String escaped = value.replace("\"", "\"\"");
        return escaped.contains(";") || escaped.contains("\"") ? "\"" + escaped + "\"" : escaped;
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
