package com.gestion.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class InventaireLigneUpdateRequest {
    @NotNull
    @DecimalMin(value = "0.0")
    private BigDecimal quantitePhysique;

    public BigDecimal getQuantitePhysique() { return quantitePhysique; }
    public void setQuantitePhysique(BigDecimal quantitePhysique) { this.quantitePhysique = quantitePhysique; }
}
