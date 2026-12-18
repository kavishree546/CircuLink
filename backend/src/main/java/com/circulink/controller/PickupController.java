package com.circulink.controller;

import com.circulink.dto.*;
import com.circulink.enums.MaterialCategory;
import com.circulink.enums.PriorityStrategyType;
import com.circulink.enums.RequestStatus;
import com.circulink.service.PickupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/pickups")
@Tag(name = "Pickups", description = "Pickup request lifecycle, priority dispatch, and concurrency-safe acceptance")
public class PickupController {

    private final PickupService pickupService;

    public PickupController(PickupService pickupService) {
        this.pickupService = pickupService;
    }

    @PostMapping
    @PreAuthorize("hasRole('HOUSEHOLD')")
    @Operation(summary = "Create a new recyclable pickup request (Household only)")
    public ResponseEntity<PickupResponseDto> createPickup(Authentication auth,
                                                          @Valid @RequestBody PickupRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pickupService.createPickup(auth.getName(), request));
    }

    @GetMapping("/my-requests")
    @PreAuthorize("hasRole('HOUSEHOLD')")
    @Operation(summary = "List authenticated household's pickup requests")
    public ResponseEntity<List<PickupResponseDto>> getMyRequests(
            Authentication auth,
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) MaterialCategory category) {
        return ResponseEntity.ok(pickupService.getHouseholdPickups(auth.getName(), status, category));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('HOUSEHOLD')")
    @Operation(summary = "Edit a pending pickup request (Household owner only)")
    public ResponseEntity<PickupResponseDto> updatePickup(@PathVariable Long id,
                                                          Authentication auth,
                                                          @Valid @RequestBody PickupRequestDto request) {
        return ResponseEntity.ok(pickupService.updatePendingPickup(id, auth.getName(), request));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel an eligible pickup request")
    public ResponseEntity<PickupResponseDto> cancelPickup(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(pickupService.cancelPickup(id, auth.getName()));
    }

    @GetMapping("/available")
    @PreAuthorize("hasRole('COLLECTOR')")
    @Operation(summary = "View priority-ranked pending pickup requests with filters (Collector only)")
    public ResponseEntity<Page<PickupResponseDto>> getAvailablePickups(
            Authentication auth,
            @RequestParam(defaultValue = "BALANCED") PriorityStrategyType strategy,
            @RequestParam(required = false) MaterialCategory category,
            @RequestParam(required = false) String zone,
            @RequestParam(required = false) BigDecimal minValue,
            @RequestParam(required = false) BigDecimal maxValue,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(pickupService.getAvailablePickupsRanked(
                auth.getName(), strategy, category, zone, minValue, maxValue,
                fromDate, toDate, PageRequest.of(page, size)));
    }

    @GetMapping("/next-best")
    @PreAuthorize("hasRole('COLLECTOR')")
    @Operation(summary = "Get the single highest-priority pending pickup using PriorityQueue")
    public ResponseEntity<PickupResponseDto> getNextBest(
            Authentication auth,
            @RequestParam(defaultValue = "BALANCED") PriorityStrategyType strategy) {
        return ResponseEntity.ok(pickupService.getNextBestPickup(auth.getName(), strategy));
    }

    @GetMapping("/assigned")
    @PreAuthorize("hasRole('COLLECTOR')")
    @Operation(summary = "List pickups assigned to the authenticated collector")
    public ResponseEntity<List<PickupResponseDto>> getAssigned(
            Authentication auth,
            @RequestParam(required = false) RequestStatus status) {
        return ResponseEntity.ok(pickupService.getCollectorAssignedPickups(auth.getName(), status));
    }

    @PatchMapping("/{id}/accept")
    @PreAuthorize("hasRole('COLLECTOR')")
    @Operation(summary = "Atomically accept a pending pickup request (Collector only)")
    public ResponseEntity<PickupResponseDto> acceptPickup(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(pickupService.acceptPickup(id, auth.getName()));
    }

    @PatchMapping("/{id}/release")
    @PreAuthorize("hasRole('COLLECTOR')")
    @Operation(summary = "Release an accepted pickup back to PENDING queue")
    public ResponseEntity<PickupResponseDto> releaseAssignment(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(pickupService.releaseAssignment(id, auth.getName()));
    }

    @PatchMapping("/{id}/pickup")
    @PreAuthorize("hasRole('COLLECTOR')")
    @Operation(summary = "Mark accepted pickup as PICKED_UP")
    public ResponseEntity<PickupResponseDto> markPickedUp(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(pickupService.markPickedUp(id, auth.getName()));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasRole('COLLECTOR')")
    @Operation(summary = "Complete pickup with verified actual weight and credit wallets atomically")
    public ResponseEntity<PickupResponseDto> completePickup(@PathVariable Long id,
                                                            Authentication auth,
                                                            @Valid @RequestBody CompletePickupRequest request) {
        return ResponseEntity.ok(pickupService.completePickup(id, auth.getName(), request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('COLLECTOR')")
    @Operation(summary = "Update pickup status (PICKED_UP or COMPLETED)")
    public ResponseEntity<PickupResponseDto> updateStatus(@PathVariable Long id,
                                                          Authentication auth,
                                                          @Valid @RequestBody StatusUpdateRequest request) {
        if (request.getStatus() == RequestStatus.PICKED_UP) {
            return ResponseEntity.ok(pickupService.markPickedUp(id, auth.getName()));
        }
        if (request.getStatus() == RequestStatus.COMPLETED) {
            CompletePickupRequest completeReq = new CompletePickupRequest();
            completeReq.setActualWeightKg(request.getActualWeightKg());
            return ResponseEntity.ok(pickupService.completePickup(id, auth.getName(), completeReq));
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('COLLECTOR')")
    @Operation(summary = "Search pickups across multiple filter criteria")
    public ResponseEntity<List<PickupResponseDto>> searchPickups(
            @RequestParam(required = false) MaterialCategory category,
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) String zone,
            @RequestParam(required = false) BigDecimal minValue,
            @RequestParam(required = false) BigDecimal maxValue,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) Long collectorId) {
        return ResponseEntity.ok(pickupService.searchAll(
                category, status, zone, minValue, maxValue, fromDate, toDate, collectorId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get detailed pickup information")
    public ResponseEntity<PickupResponseDto> getPickup(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(pickupService.getPickupById(id, auth.getName()));
    }
}
