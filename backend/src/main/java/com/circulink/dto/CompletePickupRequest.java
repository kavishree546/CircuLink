package com.circulink.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CompletePickupRequest {

    @NotNull(message = "Actual collected weight is required")
    @DecimalMin(value = "0.1", message = "Actual weight must be at least 0.1 kg")
    @DecimalMax(value = "5000.0", message = "Actual weight cannot exceed 5000 kg")
    private BigDecimal actualWeightKg;

    private String notes;

    public BigDecimal getActualWeightKg() {
        return actualWeightKg;
    }

    public void setActualWeightKg(BigDecimal actualWeightKg) {
        this.actualWeightKg = actualWeightKg;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
