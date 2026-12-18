package com.circulink.service;

import com.circulink.dto.ScheduleRequestDto;
import com.circulink.dto.ScheduleResponseDto;
import com.circulink.enums.NotificationType;
import com.circulink.enums.ScheduleStatus;
import com.circulink.exception.InvalidRequestException;
import com.circulink.exception.ResourceNotFoundException;
import com.circulink.model.PickupRequest;
import com.circulink.model.Schedule;
import com.circulink.model.User;
import com.circulink.repository.PickupRepository;
import com.circulink.repository.ScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ScheduleService {

    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final ScheduleRepository scheduleRepository;
    private final PickupRepository pickupRepository;
    private final UserService userService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public ScheduleService(ScheduleRepository scheduleRepository,
                           PickupRepository pickupRepository,
                           UserService userService,
                           NotificationService notificationService,
                           AuditService auditService) {
        this.scheduleRepository = scheduleRepository;
        this.pickupRepository = pickupRepository;
        this.userService = userService;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    @Transactional
    public ScheduleResponseDto createSchedule(String username, ScheduleRequestDto dto) {
        User user = userService.getByUsername(username);
        LocalDateTime start = dto.getScheduledAt();
        LocalDateTime end = start.plusMinutes(dto.getDurationMinutes());

        if (scheduleRepository.existsOverlappingSchedule(user.getId(), start, end, null)) {
            throw new InvalidRequestException("Schedule conflicts with an existing slot around " + start.format(DISPLAY_FMT));
        }

        PickupRequest linkedPickup = null;
        if (dto.getPickupRequestId() != null) {
            linkedPickup = pickupRepository.findById(dto.getPickupRequestId())
                    .orElseThrow(() -> new ResourceNotFoundException("PickupRequest", dto.getPickupRequestId()));
        }

        Schedule schedule = new Schedule(
                user,
                linkedPickup,
                dto.getMaterialCategory(),
                dto.getLocation().trim(),
                start,
                end,
                dto.getNotes()
        );
        Schedule saved = scheduleRepository.save(schedule);

        auditService.log(user.getId(), "SCHEDULE_CREATED", "Schedule", saved.getId(),
                "Scheduled " + dto.getMaterialCategory() + " collection at " + start.format(DISPLAY_FMT));
        notificationService.createNotification(user, dto.getPickupRequestId(),
                NotificationType.SCHEDULE_UPDATED,
                "Collection schedule added for " + start.format(DISPLAY_FMT));

        return toDto(saved);
    }

    public List<ScheduleResponseDto> getMySchedules(String username) {
        User user = userService.getByUsername(username);
        return scheduleRepository.findByUserIdOrderByScheduledAtAsc(user.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public ScheduleResponseDto updateSchedule(Long id, String username, ScheduleRequestDto dto) {
        User user = userService.getByUsername(username);
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule", id));

        if (!schedule.getUser().getId().equals(user.getId())) {
            throw new InvalidRequestException("You can only modify your own schedules.");
        }
        if (schedule.getStatus() == ScheduleStatus.CANCELLED) {
            throw new InvalidRequestException("Cancelled schedules cannot be edited.");
        }

        LocalDateTime start = dto.getScheduledAt();
        LocalDateTime end = start.plusMinutes(dto.getDurationMinutes());
        if (scheduleRepository.existsOverlappingSchedule(user.getId(), start, end, id)) {
            throw new InvalidRequestException("Updated time overlaps with another existing schedule.");
        }

        schedule.setMaterialCategory(dto.getMaterialCategory());
        schedule.setLocation(dto.getLocation().trim());
        schedule.setScheduledAt(start);
        schedule.setEndAt(end);
        schedule.setNotes(dto.getNotes());

        Schedule saved = scheduleRepository.save(schedule);
        auditService.log(user.getId(), "SCHEDULE_UPDATED", "Schedule", saved.getId(),
                "Updated schedule #" + saved.getId() + " to " + start.format(DISPLAY_FMT));
        return toDto(saved);
    }

    @Transactional
    public void cancelSchedule(Long id, String username) {
        User user = userService.getByUsername(username);
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule", id));

        if (!schedule.getUser().getId().equals(user.getId())) {
            throw new InvalidRequestException("You can only cancel your own schedules.");
        }

        schedule.setStatus(ScheduleStatus.CANCELLED);
        scheduleRepository.save(schedule);
        auditService.log(user.getId(), "SCHEDULE_CANCELLED", "Schedule", id, "Cancelled schedule #" + id);
    }

    private ScheduleResponseDto toDto(Schedule s) {
        return new ScheduleResponseDto(
                s.getId(),
                s.getUser().getId(),
                s.getUser().getUsername(),
                s.getPickupRequest() != null ? s.getPickupRequest().getId() : null,
                s.getMaterialCategory(),
                s.getLocation(),
                s.getScheduledAt(),
                s.getEndAt(),
                s.getNotes(),
                s.getStatus()
        );
    }
}
