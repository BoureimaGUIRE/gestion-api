package com.gestion.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class PrixArticleClotureRequest {

    @NotNull
    private LocalDate dateFin;

    @NotBlank
    private String motifCloture;

    public LocalDate getDateFin() { return dateFin; }
    public String getMotifCloture() { return motifCloture; }

    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public void setMotifCloture(String motifCloture) { this.motifCloture = motifCloture; }
}
