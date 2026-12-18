package com.circulink.strategy;

import com.circulink.enums.PriorityStrategyType;
import com.circulink.model.PickupRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Strategy interface for calculating normalized pickup priority scores (0 - 100).
 * Demonstrates Java 8+ functional/default/static interface methods and the Strategy Design Pattern.
 */
public interface PriorityStrategy {

    BigDecimal calculateScore(PickupRequest request, String collectorZone);

    PriorityStrategyType getType();

    default String describeStrategy() {
        return "Priority Strategy: " + getType().name();
    }

    static double clampScore(double raw) {
        return Math.max(0.0, Math.min(100.0, raw));
    }

    static double computeValueScore(PickupRequest request, double maxReferenceValue) {
        double value = request.getEstimatedValue() != null ? request.getEstimatedValue().doubleValue() : 0.0;
        return clampScore((value / maxReferenceValue) * 100.0);
    }

    static double computeWaitingScore(PickupRequest request, double maxWaitingHours) {
        if (request.getCreatedAt() == null) {
            return 0.0;
        }
        long minutes = Math.max(0, Duration.between(request.getCreatedAt(), LocalDateTime.now()).toMinutes());
        double hours = minutes / 60.0;
        return clampScore((hours / maxWaitingHours) * 100.0);
    }

    static double computeUrgencyScore(PickupRequest request) {
        return clampScore((request.getUrgencyLevel() / 5.0) * 100.0);
    }

    static double computeZoneScore(PickupRequest request, String collectorZone) {
        if (collectorZone == null || collectorZone.isBlank() || request.getZone() == null) {
            return 50.0;
        }
        return request.getZone().equalsIgnoreCase(collectorZone.trim()) ? 100.0 : 25.0;
    }

    static BigDecimal toBigDecimal(double score) {
        return BigDecimal.valueOf(clampScore(score)).setScale(2, RoundingMode.HALF_UP);
    }
}
