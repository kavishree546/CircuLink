package com.circulink.model;

import com.circulink.enums.RequestStatus;
import com.circulink.exception.InvalidStateTransitionException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "pickup_requests", indexes = {
        @Index(name = "idx_pickup_status", columnList = "status"),
        @Index(name = "idx_pickup_zone", columnList = "zone")
})
public class PickupRequest implements Comparable<PickupRequest> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_id", nullable = false)
    private HouseholdUser household;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collector_id")
    private CollectorUser collector;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(name = "estimated_weight_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedWeightKg;

    @Column(name = "actual_weight_kg", precision = 10, scale = 2)
    private BigDecimal actualWeightKg;

    @Column(name = "estimated_value", nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedValue;

    @Column(name = "final_payout", precision = 12, scale = 2)
    private BigDecimal finalPayout;

    @Column(name = "co2_saved_kg", precision = 10, scale = 3)
    private BigDecimal co2SavedKg;

    @Column(nullable = false, length = 255)
    private String location;

    @Column(nullable = false, length = 80)
    private String zone = "Central";

    @Column(length = 500)
    private String notes;

    @Column(name = "urgency_level", nullable = false)
    private int urgencyLevel = 1;

    @Column(name = "priority_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal priorityScore = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestStatus status = RequestStatus.PENDING;

    @Column(name = "wallet_credited", nullable = false)
    private boolean walletCredited = false;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public PickupRequest() {
    }

    private PickupRequest(Builder builder) {
        this.household = builder.household;
        this.material = builder.material;
        this.estimatedWeightKg = builder.estimatedWeightKg;
        this.estimatedValue = builder.estimatedValue;
        this.location = builder.location;
        this.zone = (builder.zone == null || builder.zone.isBlank()) ? "Central" : builder.zone.trim();
        this.notes = builder.notes;
        this.urgencyLevel = Math.max(1, Math.min(5, builder.urgencyLevel));
        this.priorityScore = builder.priorityScore != null ? builder.priorityScore : BigDecimal.ZERO;
        this.status = RequestStatus.PENDING;
    }

    public static Builder builder() {
        return new Builder();
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void transitionTo(RequestStatus targetStatus) {
        if (!this.status.canTransitionTo(targetStatus)) {
            throw new InvalidStateTransitionException(this.status, targetStatus);
        }
        this.status = targetStatus;
        if (targetStatus == RequestStatus.ACCEPTED) {
            this.acceptedAt = LocalDateTime.now();
        } else if (targetStatus == RequestStatus.COMPLETED) {
            this.completedAt = LocalDateTime.now();
        }
    }

    /**
     * Natural ordering for PriorityQueue: highest priorityScore first,
     * breaking ties by oldest createdAt (FIFO fairness).
     */
    @Override
    public int compareTo(PickupRequest other) {
        int scoreCompare = other.priorityScore.compareTo(this.priorityScore);
        if (scoreCompare != 0) {
            return scoreCompare;
        }
        if (this.createdAt == null || other.createdAt == null) {
            return 0;
        }
        return this.createdAt.compareTo(other.createdAt);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public HouseholdUser getHousehold() {
        return household;
    }

    public void setHousehold(HouseholdUser household) {
        this.household = household;
    }

    public CollectorUser getCollector() {
        return collector;
    }

    public void setCollector(CollectorUser collector) {
        this.collector = collector;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public BigDecimal getEstimatedWeightKg() {
        return estimatedWeightKg;
    }

    public void setEstimatedWeightKg(BigDecimal estimatedWeightKg) {
        this.estimatedWeightKg = estimatedWeightKg;
    }

    public BigDecimal getActualWeightKg() {
        return actualWeightKg;
    }

    public void setActualWeightKg(BigDecimal actualWeightKg) {
        this.actualWeightKg = actualWeightKg;
    }

    public BigDecimal getEstimatedValue() {
        return estimatedValue;
    }

    public void setEstimatedValue(BigDecimal estimatedValue) {
        this.estimatedValue = estimatedValue;
    }

    public BigDecimal getFinalPayout() {
        return finalPayout;
    }

    public void setFinalPayout(BigDecimal finalPayout) {
        this.finalPayout = finalPayout;
    }

    public BigDecimal getCo2SavedKg() {
        return co2SavedKg;
    }

    public void setCo2SavedKg(BigDecimal co2SavedKg) {
        this.co2SavedKg = co2SavedKg;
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
        this.urgencyLevel = Math.max(1, Math.min(5, urgencyLevel));
    }

    public BigDecimal getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(BigDecimal priorityScore) {
        this.priorityScore = priorityScore;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public boolean isWalletCredited() {
        return walletCredited;
    }

    public void setWalletCredited(boolean walletCredited) {
        this.walletCredited = walletCredited;
    }

    public Long getVersion() {
        return version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getAcceptedAt() {
        return acceptedAt;
    }

    public void setAcceptedAt(LocalDateTime acceptedAt) {
        this.acceptedAt = acceptedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PickupRequest other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    public static class Builder {
        private HouseholdUser household;
        private Material material;
        private BigDecimal estimatedWeightKg;
        private BigDecimal estimatedValue;
        private String location;
        private String zone = "Central";
        private String notes;
        private int urgencyLevel = 1;
        private BigDecimal priorityScore = BigDecimal.ZERO;

        public Builder household(HouseholdUser household) {
            this.household = household;
            return this;
        }

        public Builder material(Material material) {
            this.material = material;
            return this;
        }

        public Builder estimatedWeightKg(BigDecimal estimatedWeightKg) {
            this.estimatedWeightKg = estimatedWeightKg;
            return this;
        }

        public Builder estimatedValue(BigDecimal estimatedValue) {
            this.estimatedValue = estimatedValue;
            return this;
        }

        public Builder location(String location) {
            this.location = location;
            return this;
        }

        public Builder zone(String zone) {
            this.zone = zone;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public Builder urgencyLevel(int urgencyLevel) {
            this.urgencyLevel = urgencyLevel;
            return this;
        }

        public Builder priorityScore(BigDecimal priorityScore) {
            this.priorityScore = priorityScore;
            return this;
        }

        public PickupRequest build() {
            return new PickupRequest(this);
        }
    }
}
