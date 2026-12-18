package com.circulink.controller;

import com.circulink.dto.AnalyticsResponse;
import com.circulink.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Analytics", description = "Environmental impact & earnings analytics powered by Java Streams")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/household")
    @PreAuthorize("hasRole('HOUSEHOLD')")
    @Operation(summary = "Get household recycling impact & monthly trends")
    public ResponseEntity<AnalyticsResponse> householdAnalytics(Authentication auth) {
        return ResponseEntity.ok(analyticsService.getHouseholdAnalytics(auth.getName()));
    }

    @GetMapping("/collector")
    @PreAuthorize("hasRole('COLLECTOR')")
    @Operation(summary = "Get collector performance & earnings analytics")
    public ResponseEntity<AnalyticsResponse> collectorAnalytics(Authentication auth) {
        return ResponseEntity.ok(analyticsService.getCollectorAnalytics(auth.getName()));
    }
}
