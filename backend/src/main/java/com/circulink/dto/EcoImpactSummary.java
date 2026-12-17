package com.circulink.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Immutable Value Object demonstrating Java immutability (final class, private final fields, no setters).
 */
public final class EcoImpactSummary {

    private final String username;
    private final BigDecimal totalWeightKg;
    private final BigDecimal totalCo2SavedKg;
    private final int rewardPoints;
    private final LocalDateTime calculatedAt;

    public EcoImpactSummary(String username, BigDecimal totalWeightKg,
                            BigDecimal totalCo2SavedKg, int rewardPoints) {
        this.username = username;
        this.totalWeightKg = totalWeightKg;
        this.totalCo2SavedKg = totalCo2SavedKg;
        this.rewardPoints = rewardPoints;
        this.calculatedAt = LocalDateTime.now();
    }

    public String getUsername() {
        return username;
    }

    public BigDecimal getTotalWeightKg() {
        return totalWeightKg;
    }

    public BigDecimal getTotalCo2SavedKg() {
        return totalCo2SavedKg;
    }

    public int getRewardPoints() {
        return rewardPoints;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }
}
