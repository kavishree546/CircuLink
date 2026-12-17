package com.circulink.dto;

import com.circulink.enums.MaterialCategory;
import com.circulink.enums.ScheduleStatus;

import java.time.LocalDateTime;

public class ScheduleResponseDto {

    private Long id;
    private Long userId;
    private String username;
    private Long pickupRequestId;
    private MaterialCategory materialCategory;
    private String location;
    private LocalDateTime scheduledAt;
    private LocalDateTime endAt;
    private String notes;
    private ScheduleStatus status;

    public ScheduleResponseDto(Long id, Long userId, String username, Long pickupRequestId,
                               MaterialCategory materialCategory, String location,
                               LocalDateTime scheduledAt, LocalDateTime endAt,
                               String notes, ScheduleStatus status) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.pickupRequestId = pickupRequestId;
        this.materialCategory = materialCategory;
        this.location = location;
        this.scheduledAt = scheduledAt;
        this.endAt = endAt;
        this.notes = notes;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public Long getPickupRequestId() {
        return pickupRequestId;
    }

    public MaterialCategory getMaterialCategory() {
        return materialCategory;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public LocalDateTime getEndAt() {
        return endAt;
    }

    public String getNotes() {
        return notes;
    }

    public ScheduleStatus getStatus() {
        return status;
    }
}
