package com.circulink.controller;

import com.circulink.dto.ScheduleRequestDto;
import com.circulink.dto.ScheduleResponseDto;
import com.circulink.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@Tag(name = "Schedules", description = "Collection schedule management with overlap detection")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @PostMapping
    @Operation(summary = "Add a new collection schedule")
    public ResponseEntity<ScheduleResponseDto> create(Authentication auth,
                                                      @Valid @RequestBody ScheduleRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(scheduleService.createSchedule(auth.getName(), request));
    }

    @GetMapping
    @Operation(summary = "View schedules for the authenticated user")
    public ResponseEntity<List<ScheduleResponseDto>> getMine(Authentication auth) {
        return ResponseEntity.ok(scheduleService.getMySchedules(auth.getName()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing collection schedule")
    public ResponseEntity<ScheduleResponseDto> update(@PathVariable Long id,
                                                      Authentication auth,
                                                      @Valid @RequestBody ScheduleRequestDto request) {
        return ResponseEntity.ok(scheduleService.updateSchedule(id, auth.getName(), request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel a collection schedule")
    public ResponseEntity<Void> cancel(@PathVariable Long id, Authentication auth) {
        scheduleService.cancelSchedule(id, auth.getName());
        return ResponseEntity.noContent().build();
    }
}
