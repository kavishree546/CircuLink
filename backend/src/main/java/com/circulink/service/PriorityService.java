package com.circulink.service;

import com.circulink.enums.PriorityStrategyType;
import com.circulink.model.PickupRequest;
import com.circulink.strategy.PriorityStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Ranks pending pickup requests using pluggable PriorityStrategy implementations
 * and an in-memory PriorityQueue (Max-Heap) for O(log n) dispatch ordering.
 */
@Service
public class PriorityService {

    private final Map<PriorityStrategyType, PriorityStrategy> strategyMap;

    public PriorityService(List<PriorityStrategy> strategies) {
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(PriorityStrategy::getType, Function.identity()));
    }

    public PriorityStrategy getStrategy(PriorityStrategyType type) {
        PriorityStrategyType effective = (type != null) ? type : PriorityStrategyType.BALANCED;
        return strategyMap.getOrDefault(effective, strategyMap.get(PriorityStrategyType.BALANCED));
    }

    public BigDecimal computePriorityScore(PickupRequest request, String collectorZone, PriorityStrategyType type) {
        return getStrategy(type).calculateScore(request, collectorZone);
    }

    /**
     * Builds an in-memory PriorityQueue (heap) scored for the collector's zone and strategy,
     * then drains it in strict priority order.
     */
    public List<PickupRequest> rankRequests(List<PickupRequest> candidates,
                                            String collectorZone,
                                            PriorityStrategyType strategyType) {
        if (candidates == null || candidates.isEmpty()) {
            return List.of();
        }

        PriorityStrategy strategy = getStrategy(strategyType);

        Comparator<PickupRequest> dynamicComparator = Comparator
                .<PickupRequest, BigDecimal>comparing(
                        req -> strategy.calculateScore(req, collectorZone),
                        Comparator.reverseOrder())
                .thenComparing(
                        PickupRequest::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder()));

        PriorityQueue<PickupRequest> queue = new PriorityQueue<>(dynamicComparator);
        for (PickupRequest req : candidates) {
            req.setPriorityScore(strategy.calculateScore(req, collectorZone));
            queue.offer(req);
        }

        List<PickupRequest> ranked = new ArrayList<>(queue.size());
        while (!queue.isEmpty()) {
            ranked.add(queue.poll());
        }
        return ranked;
    }

    public Optional<PickupRequest> findNextBestPickup(List<PickupRequest> candidates,
                                                      String collectorZone,
                                                      PriorityStrategyType strategyType) {
        List<PickupRequest> ranked = rankRequests(candidates, collectorZone, strategyType);
        return ranked.isEmpty() ? Optional.empty() : Optional.of(ranked.get(0));
    }
}
