package com.gestion.service;

import com.gestion.dto.request.ReglementCreateRequest;
import com.gestion.dto.response.OperationFinanciereResponse;
import com.gestion.dto.response.ReglementResponse;
import com.gestion.entity.Agent;
import com.gestion.entity.OperationFinanciere;
import com.gestion.entity.Partenaire;
import com.gestion.entity.ReglementOperation;
import com.gestion.entity.Succursale;
import com.gestion.repository.AgentRepository;
import com.gestion.repository.OperationFinanciereRepository;
import com.gestion.repository.ReglementOperationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class ReglementService {

    private static final String EN_COURS = "EN_COURS";
    private static final String PAYE = "PAYE";
    private static final String CREDIT = "CREDIT";
    private static final String DETTE = "DETTE";
    private static final String ENCAISSEMENT_CLIENT = "ENCAISSEMENT_CLIENT";
    private static final String PAIEMENT_FOURNISSEUR = "PAIEMENT_FOURNISSEUR";
    private static final Set<String> MODES_PAIEMENT = Set.of("ESPECES", "MOBILE_MONEY", "CHEQUE", "VIREMENT");

    private final ReglementOperationRepository reglementOperationRepository;
    private final OperationFinanciereRepository operationFinanciereRepository;
    private final AgentRepository agentRepository;
    private final CodeGeneratorService codeGeneratorService;
    private final JournalActiviteService journalActiviteService;

    public ReglementService(ReglementOperationRepository reglementOperationRepository,
                            OperationFinanciereRepository operationFinanciereRepository,
                            AgentRepository agentRepository,
                            CodeGeneratorService codeGeneratorService,
                            JournalActiviteService journalActiviteService) {
        this.reglementOperationRepository = reglementOperationRepository;
        this.operationFinanciereRepository = operationFinanciereRepository;
        this.agentRepository = agentRepository;
        this.codeGeneratorService = codeGeneratorService;
        this.journalActiviteService = journalActiviteService;
    }

    public List<ReglementResponse> listReglements(Long succursaleId) {
        return reglementOperationRepository.findBySuccursaleIdOrderByDateReglementDesc(requireSuccursaleId(succursaleId)).stream()
                .map(this::toReglementResponse)
                .toList();
    }

    public List<OperationFinanciereResponse> listOperationsEnCours(Long succursaleId) {
        return operationFinanciereRepository.findOperationsARegler(requireSuccursaleId(succursaleId)).stream()
                .map(this::toOperationResponse)
                .toList();
    }

    @Transactional
    public ReglementResponse createReglement(ReglementCreateRequest request, Long succursaleId, Long agentId) {
        Long currentSuccursaleId = requireSuccursaleId(succursaleId);
        Agent agent = requireAgent(agentId);
        OperationFinanciere operation = operationFinanciereRepository
                .findByIdAndSuccursaleId(request.getOperationFinanciereId(), currentSuccursaleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Opération financière introuvable"));

        validateOperation(operation);
        BigDecimal montant = amount(request.getMontant());
        if (montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le montant du règlement doit être supérieur à zéro");
        }
        if (montant.compareTo(operation.getSolde()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le montant ne peut pas dépasser le solde");
        }

        String typeReglement = normalizeTypeReglement(request.getTypeReglement());
        validateTypeCoherence(typeReglement, operation.getTypeOperation());
        String modePaiement = normalizeModePaiement(request.getModePaiement());

        ReglementOperation reglement = new ReglementOperation();
        reglement.setCodeReglement(codeGeneratorService.generateCode("REGLEMENT"));
        reglement.setOperationFinanciere(operation);
        reglement.setSuccursale(operation.getSuccursale());
        reglement.setPartenaire(operation.getPartenaire());
        reglement.setAgent(agent);
        reglement.setTypeReglement(typeReglement);
        reglement.setModePaiement(modePaiement);
        reglement.setMontant(montant);
        reglement.setReferencePaiement(normalizeOptional(request.getReferencePaiement()));
        reglement.setDateReglement(LocalDateTime.now());
        reglement.setCommentaire(normalizeOptional(request.getCommentaire()));

        BigDecimal nouveauSolde = operation.getSolde().subtract(montant).setScale(2, RoundingMode.HALF_UP);
        operation.setSolde(nouveauSolde);
        operation.setStatut(nouveauSolde.compareTo(BigDecimal.ZERO) == 0 ? PAYE : EN_COURS);
        operationFinanciereRepository.save(operation);

        ReglementOperation saved = reglementOperationRepository.save(reglement);
        journalActiviteService.logSuccess(agentId, currentSuccursaleId, "REGLEMENT", "REGLEMENT_CREATE", "ReglementOperation", saved.getId(),
                "reglement_operation", saved.getId(), saved.getCodeReglement(), "Création du règlement " + saved.getCodeReglement(),
                null,
                Map.of("codeReglement", saved.getCodeReglement(), "montant", saved.getMontant(), "typeReglement", saved.getTypeReglement()),
                Map.of("referenceOperation", operation.getReference() == null ? "" : operation.getReference(), "nouveauSolde", operation.getSolde()));
        return toReglementResponse(saved);
    }

    private void validateOperation(OperationFinanciere operation) {
        if (!EN_COURS.equals(operation.getStatut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'opération financière n'est pas en cours");
        }
        if (operation.getSolde() == null || operation.getSolde().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'opération financière n'a pas de solde à régler");
        }
        if (!CREDIT.equals(operation.getTypeOperation()) && !DETTE.equals(operation.getTypeOperation())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seules les opérations de crédit ou de dette peuvent être réglées");
        }
    }

    private void validateTypeCoherence(String typeReglement, String typeOperation) {
        if (ENCAISSEMENT_CLIENT.equals(typeReglement) && !CREDIT.equals(typeOperation)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un encaissement client doit concerner une opération de crédit");
        }
        if (PAIEMENT_FOURNISSEUR.equals(typeReglement) && !DETTE.equals(typeOperation)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un paiement fournisseur doit concerner une dette fournisseur");
        }
    }

    private String normalizeTypeReglement(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type règlement obligatoire");
        }
        String type = value.trim().toUpperCase(Locale.ROOT);
        if (!ENCAISSEMENT_CLIENT.equals(type) && !PAIEMENT_FOURNISSEUR.equals(type)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type règlement invalide");
        }
        return type;
    }

    private String normalizeModePaiement(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mode paiement obligatoire");
        }
        String mode = value.trim().toUpperCase(Locale.ROOT);
        if (!MODES_PAIEMENT.contains(mode)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mode paiement invalide");
        }
        return mode;
    }

    private ReglementResponse toReglementResponse(ReglementOperation reglement) {
        ReglementResponse response = new ReglementResponse();
        response.setId(reglement.getId());
        response.setCodeReglement(reglement.getCodeReglement());
        response.setTypeReglement(reglement.getTypeReglement());
        response.setTypeReglementLibelle(formatTypeReglement(reglement.getTypeReglement()));
        response.setModePaiement(reglement.getModePaiement());
        response.setModePaiementLibelle(formatModePaiement(reglement.getModePaiement()));
        response.setMontant(reglement.getMontant());
        response.setReferencePaiement(reglement.getReferencePaiement());
        response.setDateReglement(reglement.getDateReglement());
        response.setCommentaire(reglement.getCommentaire());
        if (reglement.getOperationFinanciere() != null) {
            response.setOperationFinanciereId(reglement.getOperationFinanciere().getId());
            response.setReferenceOperation(reglement.getOperationFinanciere().getReference());
        }
        fillPartenaire(response, reglement.getPartenaire());
        if (reglement.getAgent() != null) {
            response.setAgentId(reglement.getAgent().getId());
            response.setAgentNom(reglement.getAgent().getNom());
            response.setAgentPrenom(reglement.getAgent().getPrenom());
        }
        if (reglement.getSuccursale() != null) {
            response.setSuccursaleId(reglement.getSuccursale().getId());
            response.setSuccursaleNom(reglement.getSuccursale().getNom());
        }
        return response;
    }

    private OperationFinanciereResponse toOperationResponse(OperationFinanciere operation) {
        OperationFinanciereResponse response = new OperationFinanciereResponse();
        response.setId(operation.getId());
        response.setReference(operation.getReference());
        response.setTypeOperation(operation.getTypeOperation());
        response.setTypeOperationLibelle(formatTypeOperation(operation.getTypeOperation()));
        response.setMontant(operation.getMontant());
        response.setSolde(operation.getSolde());
        response.setDateOperation(operation.getDateOperation());
        response.setDateEcheance(operation.getDateEcheance());
        response.setStatut(operation.getStatut());
        response.setStatutLibelle(formatStatut(operation.getStatut()));
        if (operation.getPartenaire() != null) {
            response.setPartenaireId(operation.getPartenaire().getId());
            response.setPartenaireCode(operation.getPartenaire().getCodePartenaire());
            response.setPartenaireNom(operation.getPartenaire().getNom());
        }
        if (operation.getSuccursale() != null) {
            response.setSuccursaleId(operation.getSuccursale().getId());
            response.setSuccursaleNom(operation.getSuccursale().getNom());
        }
        return response;
    }

    private void fillPartenaire(ReglementResponse response, Partenaire partenaire) {
        if (partenaire == null) return;
        response.setPartenaireId(partenaire.getId());
        response.setPartenaireCode(partenaire.getCodePartenaire());
        response.setPartenaireNom(partenaire.getNom());
    }

    private String formatTypeReglement(String type) {
        if (ENCAISSEMENT_CLIENT.equals(type)) return "Encaissement client";
        if (PAIEMENT_FOURNISSEUR.equals(type)) return "Paiement fournisseur";
        return type;
    }

    private String formatTypeOperation(String type) {
        if (CREDIT.equals(type)) return "Crédit client";
        if (DETTE.equals(type)) return "Dette fournisseur";
        if ("VENTE".equals(type)) return "Vente";
        if ("DEPENSE".equals(type)) return "Dépense";
        return type;
    }

    private String formatModePaiement(String mode) {
        if ("ESPECES".equals(mode)) return "Espèces";
        if ("MOBILE_MONEY".equals(mode)) return "Mobile money";
        if ("CHEQUE".equals(mode)) return "Chèque";
        if ("VIREMENT".equals(mode)) return "Virement";
        return mode;
    }

    private String formatStatut(String statut) {
        if (EN_COURS.equals(statut)) return "En cours";
        if (PAYE.equals(statut)) return "Payé";
        if ("ANNULE".equals(statut)) return "Annulé";
        return statut;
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

    private BigDecimal amount(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }

    private String normalizeOptional(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
