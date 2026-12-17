package com.circulink.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class PickupRequestDto {

    @NotNull(message = "Material ID is required")
    private Long materialId;

    @NotNull(message = "Estimated weight is required")
    @DecimalMin(value = "0.1", message = "Estimated weight must be at least 0.1 kg")
    @DecimalMax(value = "5000.0", message = "Estimated weight cannot exceed 5000 kg")
    private BigDecimal estimatedWeightKg;

    @NotBlank(message = "Pickup location is required")
    @Size(max = 255)
    private String location;

    private String zone = "Central";

    @Size(max = 500)
    private String notes;

    @Min(value = 1, message = "Urgency level must be between 1 and 5")
    @Max(value = 5, message = "Urgency level must be between 1 and 5")
    private int urgencyLevel = 1;

    public Long getMaterialId() {
        return materialId;
    }

    public void setMaterialId(Long materialId) {
        this.materialId = materialId;
    }

    public BigDecimal getEstimatedWeightKg() {
        return estimatedWeightKg;
    }

    public void setEstimatedWeightKg(BigDecimal estimatedWeightKg) {
        this.estimatedWeightKg = estimatedWeightKg;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public int getUrgencyLevel() {
        return urgencyLevel;
    }

    public void setUrgencyLevel(int urgencyLevel) {
        this.urgencyLevel = urgencyLevel;
    }
}
