package com.gestion.dto.response;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class InventaireImportResultResponse {
    private Long inventaireId;
    private int totalLignesLues;
    private int totalLignesImportees;
    private int totalErreurs;
    private List<String> erreurs = new ArrayList<>();
    private List<Long> lignesModifiees = new ArrayList<>();
    private BigDecimal totalEcarts;

    public Long getInventaireId() { return inventaireId; }
    public int getTotalLignesLues() { return totalLignesLues; }
    public int getTotalLignesImportees() { return totalLignesImportees; }
    public int getTotalErreurs() { return totalErreurs; }
    public List<String> getErreurs() { return erreurs; }
    public List<Long> getLignesModifiees() { return lignesModifiees; }
    public BigDecimal getTotalEcarts() { return totalEcarts; }

    public void setInventaireId(Long inventaireId) { this.inventaireId = inventaireId; }
    public void setTotalLignesLues(int totalLignesLues) { this.totalLignesLues = totalLignesLues; }
    public void setTotalLignesImportees(int totalLignesImportees) { this.totalLignesImportees = totalLignesImportees; }
    public void setTotalErreurs(int totalErreurs) { this.totalErreurs = totalErreurs; }
    public void setErreurs(List<String> erreurs) { this.erreurs = erreurs; }
    public void setLignesModifiees(List<Long> lignesModifiees) { this.lignesModifiees = lignesModifiees; }
    public void setTotalEcarts(BigDecimal totalEcarts) { this.totalEcarts = totalEcarts; }
}
