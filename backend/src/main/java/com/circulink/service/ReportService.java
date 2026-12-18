package com.circulink.service;

import com.circulink.dto.MonthlyReportRowDto;
import com.circulink.enums.RequestStatus;
import com.circulink.enums.UserRole;
import com.circulink.exception.ReportExportException;
import com.circulink.model.PickupRequest;
import com.circulink.model.User;
import com.circulink.repository.PickupRepository;
import com.circulink.util.CsvUtil;
import com.circulink.util.PropertiesConfigLoader;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    private final PickupRepository pickupRepository;
    private final UserService userService;

    public ReportService(PickupRepository pickupRepository, UserService userService) {
        this.pickupRepository = pickupRepository;
        this.userService = userService;
    }

    public List<MonthlyReportRowDto> generateMonthlyReport(String username, String monthFilter) {
        User user = userService.getByUsername(username);
        List<PickupRequest> source = (user.getRole() == UserRole.COLLECTOR)
                ? pickupRepository.findByCollectorIdWithDetails(user.getId())
                : pickupRepository.findByHouseholdIdWithDetails(user.getId());

        List<PickupRequest> completed = source.stream()
                .filter(p -> p.getStatus() == RequestStatus.COMPLETED && p.getCompletedAt() != null)
                .filter(p -> monthFilter == null || monthFilter.isBlank()
                        || p.getCompletedAt().format(MONTH_FMT).equals(monthFilter.trim()))
                .toList();

        Map<String, List<PickupRequest>> grouped = completed.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getCompletedAt().format(MONTH_FMT) + "|" + p.getMaterial().getCategory().name(),
                        TreeMap::new,
                        Collectors.toList()));

        return grouped.entrySet().stream()
                .map(entry -> {
                    String[] parts = entry.getKey().split("\\|");
                    String month = parts[0];
                    String category = parts[1];
                    List<PickupRequest> items = entry.getValue();

                    BigDecimal totalWeight = items.stream()
                            .map(p -> p.getActualWeightKg() != null ? p.getActualWeightKg() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal totalPayout = items.stream()
                            .map(p -> p.getFinalPayout() != null ? p.getFinalPayout() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    int totalRewards = totalPayout.divide(BigDecimal.TEN, 0, RoundingMode.FLOOR).intValue();

                    BigDecimal totalCo2 = items.stream()
                            .map(p -> p.getCo2SavedKg() != null ? p.getCo2SavedKg() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return new MonthlyReportRowDto(
                            month,
                            category,
                            items.size(),
                            totalWeight,
                            totalPayout,
                            totalRewards,
                            totalCo2
                    );
                })
                .toList();
    }

    public String exportMonthlyCsvContent(String username, String monthFilter) throws ReportExportException {
        List<MonthlyReportRowDto> rows = generateMonthlyReport(username, monthFilter);
        String csv = CsvUtil.buildMonthlyReportCsv(rows);

        String dirName = PropertiesConfigLoader.getInstance().getString("report.export-dir", "exports");
        Path exportDir = Paths.get(dirName);
        String suffix = (monthFilter == null || monthFilter.isBlank()) ? "all" : monthFilter.trim();
        CsvUtil.writeCsvToFile(exportDir, "circulink-report-" + username + "-" + suffix + ".csv", csv);

        return csv;
    }
}
