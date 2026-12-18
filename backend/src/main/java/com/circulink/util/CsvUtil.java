package com.circulink.util;

import com.circulink.dto.MonthlyReportRowDto;
import com.circulink.exception.ReportExportException;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Handles CSV report generation using Java NIO (Files, Path) and classic BufferedWriter/FileWriter.
 */
public final class CsvUtil {

    private CsvUtil() {
    }

    public static String buildMonthlyReportCsv(List<MonthlyReportRowDto> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("Month,Material Category,Total Pickups,Total Recycled Weight (kg),Total Payout (INR),Total Reward Points,CO2 Saved (kg)\n");
        for (MonthlyReportRowDto row : rows) {
            sb.append(ValidationUtil.sanitizeCsvField(row.getMonth())).append(',')
              .append(ValidationUtil.sanitizeCsvField(row.getCategory())).append(',')
              .append(row.getTotalPickups()).append(',')
              .append(row.getTotalRecycledWeightKg()).append(',')
              .append(row.getTotalPayout()).append(',')
              .append(row.getTotalRewards()).append(',')
              .append(row.getTotalCo2SavedKg()).append('\n');
        }
        return sb.toString();
    }

    public static Path writeCsvToFile(Path directory, String fileName, String csvContent)
            throws ReportExportException {
        try {
            if (!Files.exists(directory)) {
                Files.createDirectories(directory);
            }
            Path targetPath = directory.resolve(fileName);
            File file = targetPath.toFile();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
                writer.write(csvContent);
                writer.flush();
            }
            return targetPath;
        } catch (IOException ex) {
            throw new ReportExportException("Failed to write CSV report file: " + fileName, ex);
        }
    }
}
