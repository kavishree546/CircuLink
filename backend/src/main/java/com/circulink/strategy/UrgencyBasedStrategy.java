package com.circulink.strategy;

import com.circulink.enums.PriorityStrategyType;
import com.circulink.model.PickupRequest;
import com.circulink.util.PropertiesConfigLoader;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class UrgencyBasedStrategy implements PriorityStrategy {

    @Override
    public BigDecimal calculateScore(PickupRequest request, String collectorZone) {
        double maxHours = PropertiesConfigLoader.getInstance().getDouble("priority.max-waiting-hours", 72.0);
        double waitingScore = PriorityStrategy.computeWaitingScore(request, maxHours);
        double urgencyScore = PriorityStrategy.computeUrgencyScore(request);
        double zoneScore = PriorityStrategy.computeZoneScore(request, collectorZone);

        double total = (0.50 * waitingScore) + (0.35 * urgencyScore) + (0.15 * zoneScore);
        return PriorityStrategy.toBigDecimal(total);
    }

    @Override
    public PriorityStrategyType getType() {
        return PriorityStrategyType.URGENCY;
    }
}
