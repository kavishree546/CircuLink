package com.circulink.scheduler;

import com.circulink.enums.NotificationType;
import com.circulink.enums.PriorityStrategyType;
import com.circulink.enums.RequestStatus;
import com.circulink.model.PickupRequest;
import com.circulink.repository.PickupRepository;
import com.circulink.service.AuditService;
import com.circulink.service.NotificationService;
import com.circulink.service.PriorityService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Managed Spring background scheduler that periodically escalates stale PENDING requests
 * and expires long-unclaimed requests without creating unmanaged threads.
 */
@Component
public class RequestAgingScheduler {

    private final PickupRepository pickupRepository;
    private final PriorityService priorityService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    private final long staleHours;
    private final long expireHours;

    // Prevents duplicate escalation notifications across frequent runs
    private final ConcurrentHashMap<Long, LocalDateTime> escalatedTracker = new ConcurrentHashMap<>();
    private final AtomicInteger cycleCounter = new AtomicInteger(0);

    public RequestAgingScheduler(PickupRepository pickupRepository,
                                 PriorityService priorityService,
                                 NotificationService notificationService,
                                 AuditService auditService,
                                 @Value("${app.pickup.stale-hours:24}") long staleHours,
                                 @Value("${app.pickup.expire-hours:72}") long expireHours) {
        this.pickupRepository = pickupRepository;
        this.priorityService = priorityService;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.staleHours = staleHours;
        this.expireHours = expireHours;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.aging-interval-ms:300000}")
    @Transactional
    public void processAgingRequests() {
        cycleCounter.incrementAndGet();
        LocalDateTime now = LocalDateTime.now();

        expireOldRequests(now);
        escalateStaleRequests(now);
    }

    private void expireOldRequests(LocalDateTime now) {
        LocalDateTime expireCutoff = now.minusHours(expireHours);
        List<PickupRequest> expiredCandidates =
                pickupRepository.findByStatusAndCreatedAtBefore(RequestStatus.PENDING, expireCutoff);

        for (PickupRequest req : expiredCandidates) {
            if (req.getStatus() == RequestStatus.PENDING) {
                req.transitionTo(RequestStatus.EXPIRED);
                pickupRepository.save(req);
                escalatedTracker.remove(req.getId());

                auditService.log(req.getHousehold().getId(), "PICKUP_EXPIRED", "PickupRequest", req.getId(),
                        "Auto-expired pickup #" + req.getId() + " after " + expireHours + " hours.");
                notificationService.createNotification(req.getHousehold(), req.getId(),
                        NotificationType.PICKUP_EXPIRED,
                        "Pickup #" + req.getId() + " expired after " + expireHours + " hours with no collector match.");
            }
        }
    }

    private void escalateStaleRequests(LocalDateTime now) {
        LocalDateTime staleCutoff = now.minusHours(staleHours);
        List<PickupRequest> staleCandidates =
                pickupRepository.findByStatusAndCreatedAtBefore(RequestStatus.PENDING, staleCutoff);

        for (PickupRequest req : staleCandidates) {
            if (req.getStatus() == RequestStatus.PENDING && req.getUrgencyLevel() < 5) {
                LocalDateTime lastEscalated = escalatedTracker.get(req.getId());
                if (lastEscalated == null || lastEscalated.isBefore(now.minusHours(12))) {
                    req.setUrgencyLevel(req.getUrgencyLevel() + 1);
                    req.setPriorityScore(priorityService.computePriorityScore(
                            req, req.getZone(), PriorityStrategyType.BALANCED));
                    pickupRepository.save(req);
                    escalatedTracker.put(req.getId(), now);

                    auditService.log(req.getHousehold().getId(), "PICKUP_URGENCY_ESCALATED",
                            "PickupRequest", req.getId(),
                            "Boosted urgency of stale pickup #" + req.getId() + " to level " + req.getUrgencyLevel());
                }
            }
        }
    }

    public int getCompletedCycles() {
        return cycleCounter.get();
    }
}
