package com.circulink.strategy;

import com.circulink.enums.PriorityStrategyType;
import com.circulink.model.PickupRequest;
import com.circulink.util.PropertiesConfigLoader;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class BalancedPriorityStrategy implements PriorityStrategy {

    @Override
    public BigDecimal calculateScore(PickupRequest request, String collectorZone) {
        PropertiesConfigLoader config = PropertiesConfigLoader.getInstance();
        double wValue = config.getDouble("priority.weight.value", 0.40);
        double wWaiting = config.getDouble("priority.weight.waiting", 0.30);
        double wUrgency = config.getDouble("priority.weight.urgency", 0.20);
        double wZone = config.getDouble("priority.weight.zone", 0.10);
        double maxVal = config.getDouble("priority.max-reference-value", 1000.0);
        double maxHours = config.getDouble("priority.max-waiting-hours", 72.0);

        double valueScore = PriorityStrategy.computeValueScore(request, maxVal);
        double waitingScore = PriorityStrategy.computeWaitingScore(request, maxHours);
        double urgencyScore = PriorityStrategy.computeUrgencyScore(request);
        double zoneScore = PriorityStrategy.computeZoneScore(request, collectorZone);

        double total = (wValue * valueScore)
                + (wWaiting * waitingScore)
                + (wUrgency * urgencyScore)
                + (wZone * zoneScore);

        return PriorityStrategy.toBigDecimal(total);
    }

    @Override
    public PriorityStrategyType getType() {
        return PriorityStrategyType.BALANCED;
    }
}
