package com.circulink.dto;

import java.math.BigDecimal;

public final class MonthlyReportRowDto {

    private final String month;
    private final String category;
    private final long totalPickups;
    private final BigDecimal totalRecycledWeightKg;
    private final BigDecimal totalPayout;
    private final int totalRewards;
    private final BigDecimal totalCo2SavedKg;

    public MonthlyReportRowDto(String month, String category, long totalPickups,
                               BigDecimal totalRecycledWeightKg, BigDecimal totalPayout,
                               int totalRewards, BigDecimal totalCo2SavedKg) {
        this.month = month;
        this.category = category;
        this.totalPickups = totalPickups;
        this.totalRecycledWeightKg = totalRecycledWeightKg;
        this.totalPayout = totalPayout;
        this.totalRewards = totalRewards;
        this.totalCo2SavedKg = totalCo2SavedKg;
    }

    public String getMonth() {
        return month;
    }

    public String getCategory() {
        return category;
    }

    public long getTotalPickups() {
        return totalPickups;
    }

    public BigDecimal getTotalRecycledWeightKg() {
        return totalRecycledWeightKg;
    }

    public BigDecimal getTotalPayout() {
        return totalPayout;
    }

    public int getTotalRewards() {
        return totalRewards;
    }

    public BigDecimal getTotalCo2SavedKg() {
        return totalCo2SavedKg;
    }
}
