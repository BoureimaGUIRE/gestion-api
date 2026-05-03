package com.gestion.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class InventaireCorrectionCreateRequest {
    @NotNull
    private Long inventaireId;
    @NotBlank
    private String motif;
    private String typeCorrection;
    private String priorite;
    @Valid
    @NotEmpty
    private List<Ligne> lignes;

    public Long getInventaireId() { return inventaireId; }
    public String getMotif() { return motif; }
    public String getTypeCorrection() { return typeCorrection; }
    public String getPriorite() { return priorite; }
    public List<Ligne> getLignes() { return lignes; }
    public void setInventaireId(Long inventaireId) { this.inventaireId = inventaireId; }
    public void setMotif(String motif) { this.motif = motif; }
    public void setTypeCorrection(String typeCorrection) { this.typeCorrection = typeCorrection; }
    public void setPriorite(String priorite) { this.priorite = priorite; }
    public void setLignes(List<Ligne> lignes) { this.lignes = lignes; }

    public static class Ligne {
        @NotNull
        private Long inventaireLigneId;
        @NotNull
        @DecimalMin(value = "0.0")
        private BigDecimal quantitePhysiqueApres;
        private String commentaire;

        public Long getInventaireLigneId() { return inventaireLigneId; }
        public BigDecimal getQuantitePhysiqueApres() { return quantitePhysiqueApres; }
        public String getCommentaire() { return commentaire; }
        public void setInventaireLigneId(Long inventaireLigneId) { this.inventaireLigneId = inventaireLigneId; }
        public void setQuantitePhysiqueApres(BigDecimal quantitePhysiqueApres) { this.quantitePhysiqueApres = quantitePhysiqueApres; }
        public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    }
}
