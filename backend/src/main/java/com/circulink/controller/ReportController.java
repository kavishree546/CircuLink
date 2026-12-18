package com.circulink.controller;

import com.circulink.dto.MonthlyReportRowDto;
import com.circulink.exception.ReportExportException;
import com.circulink.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Monthly recycling analytics and CSV export")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/monthly")
    @Operation(summary = "Get monthly recycling breakdown")
    public ResponseEntity<List<MonthlyReportRowDto>> getMonthlyReport(
            Authentication auth,
            @RequestParam(required = false) String month) {
        return ResponseEntity.ok(reportService.generateMonthlyReport(auth.getName(), month));
    }

    @GetMapping("/export")
    @Operation(summary = "Download monthly recycling report as CSV")
    public ResponseEntity<byte[]> exportCsv(Authentication auth,
                                            @RequestParam(required = false) String month)
            throws ReportExportException {
        String csv = reportService.exportMonthlyCsvContent(auth.getName(), month);
        String filename = "circulink-eco-report-" + (month == null || month.isBlank() ? "all" : month) + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.getBytes());
    }
}
