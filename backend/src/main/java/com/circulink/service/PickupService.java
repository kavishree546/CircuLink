package com.circulink.service;

import com.circulink.dto.CompletePickupRequest;
import com.circulink.dto.PickupRequestDto;
import com.circulink.dto.PickupResponseDto;
import com.circulink.enums.MaterialCategory;
import com.circulink.enums.NotificationType;
import com.circulink.enums.PriorityStrategyType;
import com.circulink.enums.RequestStatus;
import com.circulink.event.PickupLifecycleEvent;
import com.circulink.exception.*;
import com.circulink.model.*;
import com.circulink.repository.PickupRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Predicate;

@Service
public class PickupService {

    private final PickupRepository pickupRepository;
    private final UserService userService;
    private final MaterialService materialService;
    private final PriorityService priorityService;
    private final WalletService walletService;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    // Fine-grained per-request ReentrantLock map for in-JVM thread safety demonstration
    private final ConcurrentHashMap<Long, ReentrantLock> requestLocks = new ConcurrentHashMap<>();

    public PickupService(PickupRepository pickupRepository,
                         UserService userService,
                         MaterialService materialService,
                         PriorityService priorityService,
                         WalletService walletService,
                         AuditService auditService,
                         ApplicationEventPublisher eventPublisher) {
        this.pickupRepository = pickupRepository;
        this.userService = userService;
        this.materialService = materialService;
        this.priorityService = priorityService;
        this.walletService = walletService;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PickupResponseDto createPickup(String username, PickupRequestDto dto) {
        User user = userService.getByUsername(username);
        if (!(user instanceof HouseholdUser household)) {
            throw new InvalidRequestException("Only household users can create pickup requests.");
        }

        Material material = materialService.getEntityById(dto.getMaterialId());
        if (!material.isActive()) {
            throw new InvalidRequestException("Selected material category is currently inactive.");
        }

        BigDecimal estimatedValue = material.calculateValue(dto.getEstimatedWeightKg());
        String effectiveZone = (dto.getZone() == null || dto.getZone().isBlank())
                ? household.getZone()
                : dto.getZone().trim();

        PickupRequest request = PickupRequest.builder()
                .household(household)
                .material(material)
                .estimatedWeightKg(dto.getEstimatedWeightKg())
                .estimatedValue(estimatedValue)
                .location(dto.getLocation().trim())
                .zone(effectiveZone)
                .notes(dto.getNotes())
                .urgencyLevel(dto.getUrgencyLevel())
                .build();
        request.setCreatedAt(LocalDateTime.now());
        request.setPriorityScore(priorityService.computePriorityScore(request, effectiveZone, PriorityStrategyType.BALANCED));

        PickupRequest saved = pickupRepository.save(request);

        auditService.log(household.getId(), "PICKUP_CREATED", "PickupRequest", saved.getId(),
                "Created pickup #" + saved.getId() + " for " + material.getName() + " (" + dto.getEstimatedWeightKg() + " kg)");

        eventPublisher.publishEvent(new PickupLifecycleEvent(
                household,
                saved.getId(),
                NotificationType.PICKUP_CREATED,
                "Pickup #" + saved.getId() + " (" + material.getName() + ") created. Estimated value: Rs." + estimatedValue
        ));

        return toDto(saved);
    }

    @Transactional
    public PickupResponseDto updatePendingPickup(Long id, String username, PickupRequestDto dto) {
        PickupRequest pickup = getDetailedEntity(id);
        if (!pickup.getHousehold().getUsername().equals(username)) {
            throw new InvalidRequestException("You can only edit your own pickup requests.");
        }
        if (pickup.getStatus() != RequestStatus.PENDING) {
            throw new InvalidStateTransitionException("Only PENDING pickup requests can be edited.");
        }

        Material material = materialService.getEntityById(dto.getMaterialId());
        BigDecimal estimatedValue = material.calculateValue(dto.getEstimatedWeightKg());

        pickup.setMaterial(material);
        pickup.setEstimatedWeightKg(dto.getEstimatedWeightKg());
        pickup.setEstimatedValue(estimatedValue);
        pickup.setLocation(dto.getLocation().trim());
        pickup.setZone((dto.getZone() == null || dto.getZone().isBlank()) ? pickup.getZone() : dto.getZone().trim());
        pickup.setNotes(dto.getNotes());
        pickup.setUrgencyLevel(dto.getUrgencyLevel());
        pickup.setPriorityScore(priorityService.computePriorityScore(pickup, pickup.getZone(), PriorityStrategyType.BALANCED));

        PickupRequest saved = pickupRepository.save(pickup);
        auditService.log(pickup.getHousehold().getId(), "PICKUP_UPDATED", "PickupRequest", saved.getId(),
                "Updated pending pickup #" + saved.getId());
        return toDto(saved);
    }

    @Transactional
    public PickupResponseDto cancelPickup(Long id, String username) {
        PickupRequest pickup = getDetailedEntity(id);
        User actor = userService.getByUsername(username);

        boolean isOwner = pickup.getHousehold().getId().equals(actor.getId());
        boolean isAssignedCollector = pickup.getCollector() != null && pickup.getCollector().getId().equals(actor.getId());
        if (!isOwner && !isAssignedCollector) {
            throw new InvalidRequestException("You are not authorized to cancel this pickup.");
        }

        pickup.transitionTo(RequestStatus.CANCELLED);
        PickupRequest saved = pickupRepository.save(pickup);

        auditService.log(actor.getId(), "PICKUP_CANCELLED", "PickupRequest", saved.getId(),
                "Pickup #" + saved.getId() + " cancelled by " + actor.getUsername());

        eventPublisher.publishEvent(new PickupLifecycleEvent(
                pickup.getHousehold(),
                saved.getId(),
                NotificationType.PICKUP_CANCELLED,
                "Pickup #" + saved.getId() + " has been cancelled."
        ));

        return toDto(saved);
    }

    /**
     * Thread-safe and DB-atomic pickup acceptance.
     * Prevents race conditions both within a single JVM (ReentrantLock) and across nodes
     * (conditional UPDATE ... WHERE id = ? AND status = 'PENDING').
     */
    @Transactional
    public PickupResponseDto acceptPickup(Long requestId, String collectorUsername) {
        User actor = userService.getByUsername(collectorUsername);
        if (!(actor instanceof CollectorUser collector)) {
            throw new InvalidRequestException("Only collectors can accept pickup requests.");
        }

        ReentrantLock lock = requestLocks.computeIfAbsent(requestId, key -> new ReentrantLock());
        lock.lock();
        try {
            if (!pickupRepository.existsById(requestId)) {
                throw new ResourceNotFoundException("PickupRequest", requestId);
            }

            int updatedRows = pickupRepository.claimPickupAtomically(requestId, collector, LocalDateTime.now());
            if (updatedRows == 0) {
                throw new RequestAlreadyClaimedException(requestId);
            }

            PickupRequest claimed = getDetailedEntity(requestId);

            auditService.log(collector.getId(), "PICKUP_ACCEPTED", "PickupRequest", claimed.getId(),
                    "Collector " + collector.getUsername() + " accepted pickup #" + claimed.getId());

            eventPublisher.publishEvent(new PickupLifecycleEvent(
                    claimed.getHousehold(),
                    claimed.getId(),
                    NotificationType.PICKUP_ACCEPTED,
                    "Collector " + collector.getUsername() + " accepted your pickup #" + claimed.getId() + "!"
            ));

            return toDto(claimed);
        } finally {
            lock.unlock();
        }
    }

    @Transactional
    public PickupResponseDto releaseAssignment(Long requestId, String collectorUsername) {
        PickupRequest pickup = getDetailedEntity(requestId);
        if (pickup.getCollector() == null || !pickup.getCollector().getUsername().equals(collectorUsername)) {
            throw new InvalidRequestException("Only the assigned collector can release this assignment.");
        }
        if (pickup.getStatus() != RequestStatus.ACCEPTED) {
            throw new InvalidStateTransitionException("Only ACCEPTED pickups can be released back to PENDING.");
        }

        pickup.transitionTo(RequestStatus.PENDING);
        pickup.setCollector(null);
        pickup.setAcceptedAt(null);
        PickupRequest saved = pickupRepository.save(pickup);

        auditService.log(userService.getByUsername(collectorUsername).getId(), "PICKUP_RELEASED",
                "PickupRequest", saved.getId(), "Assignment released back to PENDING queue.");
        return toDto(saved);
    }

    @Transactional
    public PickupResponseDto markPickedUp(Long requestId, String collectorUsername) {
        PickupRequest pickup = getDetailedEntity(requestId);
        verifyAssignedCollector(pickup, collectorUsername);

        pickup.transitionTo(RequestStatus.PICKED_UP);
        PickupRequest saved = pickupRepository.save(pickup);

        auditService.log(pickup.getCollector().getId(), "PICKUP_STARTED", "PickupRequest", saved.getId(),
                "Material collected and in transit for pickup #" + saved.getId());

        eventPublisher.publishEvent(new PickupLifecycleEvent(
                pickup.getHousehold(),
                saved.getId(),
                NotificationType.PICKUP_STARTED,
                "Collector " + collectorUsername + " has picked up your material for request #" + saved.getId()
        ));

        return toDto(saved);
    }

    /**
     * Transactional pickup completion: verifies actual weight, calculates payout + CO2,
     * credits wallets idempotently, sends notifications, and creates audit entries.
     */
    @Transactional
    public PickupResponseDto completePickup(Long requestId, String collectorUsername, CompletePickupRequest req) {
        PickupRequest pickup = getDetailedEntity(requestId);
        verifyAssignedCollector(pickup, collectorUsername);

        if (pickup.isWalletCredited()) {
            throw new InvalidStateTransitionException("Wallet has already been credited for pickup #" + requestId);
        }
        if (req.getActualWeightKg() == null || req.getActualWeightKg().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("Actual collected weight must be greater than zero before completion.");
        }

        pickup.transitionTo(RequestStatus.COMPLETED);

        Material material = pickup.getMaterial();
        BigDecimal finalPayout = material.calculateValue(req.getActualWeightKg());
        BigDecimal co2Saved = material.calculateCo2Saved(req.getActualWeightKg());

        pickup.setActualWeightKg(req.getActualWeightKg());
        pickup.setFinalPayout(finalPayout);
        pickup.setCo2SavedKg(co2Saved);
        if (req.getNotes() != null && !req.getNotes().isBlank()) {
            pickup.setNotes(req.getNotes().trim());
        }

        int points = walletService.creditForCompletedPickup(pickup, finalPayout, req.getActualWeightKg(), co2Saved);
        pickup.setWalletCredited(true);

        PickupRequest saved = pickupRepository.save(pickup);

        auditService.log(pickup.getCollector().getId(), "PICKUP_COMPLETED", "PickupRequest", saved.getId(),
                "Completed pickup #" + saved.getId() + " (" + req.getActualWeightKg() + " kg, Rs." + finalPayout + ")");

        eventPublisher.publishEvent(new PickupLifecycleEvent(
                pickup.getHousehold(),
                saved.getId(),
                NotificationType.PICKUP_COMPLETED,
                "Pickup #" + saved.getId() + " completed! Earned Rs." + finalPayout + " and " + points + " eco-points."
        ));

        return toDto(saved);
    }

    public List<PickupResponseDto> getHouseholdPickups(String username, RequestStatus status, MaterialCategory category) {
        User user = userService.getByUsername(username);
        return pickupRepository.findByHouseholdIdWithDetails(user.getId())
                .stream()
                .filter(p -> status == null || p.getStatus() == status)
                .filter(p -> category == null || p.getMaterial().getCategory() == category)
                .map(this::toDto)
                .toList();
    }

    public List<PickupResponseDto> getCollectorAssignedPickups(String collectorUsername, RequestStatus status) {
        User user = userService.getByUsername(collectorUsername);
        return pickupRepository.findByCollectorIdWithDetails(user.getId())
                .stream()
                .filter(p -> status == null || p.getStatus() == status)
                .map(this::toDto)
                .toList();
    }

    public Page<PickupResponseDto> getAvailablePickupsRanked(String collectorUsername,
                                                           PriorityStrategyType strategy,
                                                           MaterialCategory category,
                                                           String zone,
                                                           BigDecimal minValue,
                                                           BigDecimal maxValue,
                                                           LocalDate fromDate,
                                                           LocalDate toDate,
                                                           Pageable pageable) {
        User collector = userService.getByUsername(collectorUsername);
        List<PickupRequest> pending = pickupRepository.findByStatusRanked(RequestStatus.PENDING);

        Predicate<PickupRequest> filter = buildFilterPredicate(category, null, zone, minValue, maxValue, fromDate, toDate, null);
        List<PickupRequest> filtered = pending.stream().filter(filter).toList();

        List<PickupRequest> ranked = priorityService.rankRequests(filtered, collector.getZone(), strategy);
        List<PickupResponseDto> allDtos = ranked.stream().map(this::toDto).toList();

        int start = (int) pageable.getOffset();
        if (start >= allDtos.size()) {
            return new PageImpl<>(List.of(), pageable, allDtos.size());
        }
        int end = Math.min(start + pageable.getPageSize(), allDtos.size());
        return new PageImpl<>(allDtos.subList(start, end), pageable, allDtos.size());
    }

    public PickupResponseDto getNextBestPickup(String collectorUsername, PriorityStrategyType strategy) {
        User collector = userService.getByUsername(collectorUsername);
        List<PickupRequest> pending = pickupRepository.findByStatusRanked(RequestStatus.PENDING);
        PickupRequest best = priorityService.findNextBestPickup(pending, collector.getZone(), strategy)
                .orElseThrow(() -> new ResourceNotFoundException("No pending pickup requests currently available."));
        return toDto(best);
    }

    public PickupResponseDto getPickupById(Long id, String username) {
        PickupRequest pickup = getDetailedEntity(id);
        User user = userService.getByUsername(username);
        if (user instanceof HouseholdUser && !pickup.getHousehold().getId().equals(user.getId())) {
            throw new InvalidRequestException("You can only view your own pickup requests.");
        }
        return toDto(pickup);
    }

    public List<PickupResponseDto> searchAll(MaterialCategory category,
                                             RequestStatus status,
                                             String zone,
                                             BigDecimal minValue,
                                             BigDecimal maxValue,
                                             LocalDate fromDate,
                                             LocalDate toDate,
                                             Long collectorId) {
        Predicate<PickupRequest> predicate = buildFilterPredicate(
                category, status, zone, minValue, maxValue, fromDate, toDate, collectorId);

        return pickupRepository.findAllWithDetails()
                .stream()
                .filter(predicate)
                .map(this::toDto)
                .toList();
    }

    private Predicate<PickupRequest> buildFilterPredicate(MaterialCategory category,
                                                            RequestStatus status,
                                                            String zone,
                                                            BigDecimal minValue,
                                                            BigDecimal maxValue,
                                                            LocalDate fromDate,
                                                            LocalDate toDate,
                                                            Long collectorId) {
        Predicate<PickupRequest> predicate = p -> true;

        if (category != null) {
            predicate = predicate.and(p -> p.getMaterial().getCategory() == category);
        }
        if (status != null) {
            predicate = predicate.and(p -> p.getStatus() == status);
        }
        if (zone != null && !zone.isBlank()) {
            String z = zone.trim().toLowerCase();
            predicate = predicate.and(p ->
                    (p.getZone() != null && p.getZone().toLowerCase().contains(z))
                    || (p.getLocation() != null && p.getLocation().toLowerCase().contains(z)));
        }
        if (minValue != null) {
            predicate = predicate.and(p -> p.getEstimatedValue().compareTo(minValue) >= 0);
        }
        if (maxValue != null) {
            predicate = predicate.and(p -> p.getEstimatedValue().compareTo(maxValue) <= 0);
        }
        if (fromDate != null) {
            predicate = predicate.and(p -> p.getCreatedAt() != null && !p.getCreatedAt().toLocalDate().isBefore(fromDate));
        }
        if (toDate != null) {
            predicate = predicate.and(p -> p.getCreatedAt() != null && !p.getCreatedAt().toLocalDate().isAfter(toDate));
        }
        if (collectorId != null) {
            predicate = predicate.and(p -> p.getCollector() != null && p.getCollector().getId().equals(collectorId));
        }
        return predicate;
    }

    private PickupRequest getDetailedEntity(Long id) {
        return pickupRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("PickupRequest", id));
    }

    private void verifyAssignedCollector(PickupRequest pickup, String collectorUsername) {
        if (pickup.getCollector() == null || !pickup.getCollector().getUsername().equals(collectorUsername)) {
            throw new InvalidRequestException("Only the assigned collector can perform this action.");
        }
    }

    public PickupResponseDto toDto(PickupRequest p) {
        PickupResponseDto dto = new PickupResponseDto();
        dto.setId(p.getId());
        dto.setHouseholdId(p.getHousehold().getId());
        dto.setHouseholdUsername(p.getHousehold().getUsername());
        dto.setHouseholdPhone(p.getHousehold().getPhone());
        if (p.getCollector() != null) {
            dto.setCollectorId(p.getCollector().getId());
            dto.setCollectorUsername(p.getCollector().getUsername());
            dto.setCollectorPhone(p.getCollector().getPhone());
        }
        dto.setMaterialId(p.getMaterial().getId());
        dto.setMaterialName(p.getMaterial().getName());
        dto.setMaterialCategory(p.getMaterial().getCategory());
        dto.setPricePerKg(p.getMaterial().getPricePerKg());
        dto.setEstimatedWeightKg(p.getEstimatedWeightKg());
        dto.setActualWeightKg(p.getActualWeightKg());
        dto.setEstimatedValue(p.getEstimatedValue());
        dto.setFinalPayout(p.getFinalPayout());
        dto.setCo2SavedKg(p.getCo2SavedKg());
        dto.setLocation(p.getLocation());
        dto.setZone(p.getZone());
        dto.setNotes(p.getNotes());
        dto.setUrgencyLevel(p.getUrgencyLevel());
        dto.setPriorityScore(p.getPriorityScore());
        dto.setStatus(p.getStatus());
        dto.setWalletCredited(p.isWalletCredited());
        dto.setCreatedAt(p.getCreatedAt());
        dto.setUpdatedAt(p.getUpdatedAt());
        dto.setAcceptedAt(p.getAcceptedAt());
        dto.setCompletedAt(p.getCompletedAt());
        return dto;
    }
}
