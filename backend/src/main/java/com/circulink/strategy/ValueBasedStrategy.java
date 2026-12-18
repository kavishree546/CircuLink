package com.circulink.strategy;

import com.circulink.enums.PriorityStrategyType;
import com.circulink.model.PickupRequest;
import com.circulink.util.PropertiesConfigLoader;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ValueBasedStrategy implements PriorityStrategy {

    @Override
    public BigDecimal calculateScore(PickupRequest request, String collectorZone) {
        double maxVal = PropertiesConfigLoader.getInstance().getDouble("priority.max-reference-value", 1000.0);
        double valueScore = PriorityStrategy.computeValueScore(request, maxVal);
        double urgencyScore = PriorityStrategy.computeUrgencyScore(request);
        double zoneScore = PriorityStrategy.computeZoneScore(request, collectorZone);

        double total = (0.75 * valueScore) + (0.15 * urgencyScore) + (0.10 * zoneScore);
        return PriorityStrategy.toBigDecimal(total);
    }

    @Override
    public PriorityStrategyType getType() {
        return PriorityStrategyType.VALUE;
    }
}
