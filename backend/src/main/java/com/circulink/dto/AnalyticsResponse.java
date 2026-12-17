package com.circulink.dto;

import java.math.BigDecimal;
import java.util.List;

public class AnalyticsResponse {

    private final long totalCompletedPickups;
    private final long totalActivePickups;
    private final BigDecimal totalRecycledWeightKg;
    private final BigDecimal totalAmount;
    private final int rewardPoints;
    private final BigDecimal totalCo2SavedKg;
    private final List<CategoryBreakdownDto> categoryBreakdown;
    private final List<MonthlyStatDto> monthlyHistory;

    public AnalyticsResponse(long totalCompletedPickups, long totalActivePickups,
                             BigDecimal totalRecycledWeightKg, BigDecimal totalAmount,
                             int rewardPoints, BigDecimal totalCo2SavedKg,
                             List<CategoryBreakdownDto> categoryBreakdown,
                             List<MonthlyStatDto> monthlyHistory) {
        this.totalCompletedPickups = totalCompletedPickups;
        this.totalActivePickups = totalActivePickups;
        this.totalRecycledWeightKg = totalRecycledWeightKg;
        this.totalAmount = totalAmount;
        this.rewardPoints = rewardPoints;
        this.totalCo2SavedKg = totalCo2SavedKg;
        this.categoryBreakdown = categoryBreakdown;
        this.monthlyHistory = monthlyHistory;
    }

    public long getTotalCompletedPickups() {
        return totalCompletedPickups;
    }

    public long getTotalActivePickups() {
        return totalActivePickups;
    }

    public BigDecimal getTotalRecycledWeightKg() {
        return totalRecycledWeightKg;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public int getRewardPoints() {
        return rewardPoints;
    }

    public BigDecimal getTotalCo2SavedKg() {
        return totalCo2SavedKg;
    }

    public List<CategoryBreakdownDto> getCategoryBreakdown() {
        return categoryBreakdown;
    }

    public List<MonthlyStatDto> getMonthlyHistory() {
        return monthlyHistory;
    }

    public static final class CategoryBreakdownDto {
        private final String category;
        private final long pickupCount;
        private final BigDecimal weightKg;
        private final BigDecimal value;
        private final BigDecimal co2SavedKg;

        public CategoryBreakdownDto(String category, long pickupCount, BigDecimal weightKg,
                                    BigDecimal value, BigDecimal co2SavedKg) {
            this.category = category;
            this.pickupCount = pickupCount;
            this.weightKg = weightKg;
            this.value = value;
            this.co2SavedKg = co2SavedKg;
        }

        public String getCategory() {
            return category;
        }

        public long getPickupCount() {
            return pickupCount;
        }

        public BigDecimal getWeightKg() {
            return weightKg;
        }

        public BigDecimal getValue() {
            return value;
        }

        public BigDecimal getCo2SavedKg() {
            return co2SavedKg;
        }
    }

    public static final class MonthlyStatDto {
        private final String month;
        private final long pickups;
        private final BigDecimal weightKg;
        private final BigDecimal amount;
        private final BigDecimal co2SavedKg;

        public MonthlyStatDto(String month, long pickups, BigDecimal weightKg,
                              BigDecimal amount, BigDecimal co2SavedKg) {
            this.month = month;
            this.pickups = pickups;
            this.weightKg = weightKg;
            this.amount = amount;
            this.co2SavedKg = co2SavedKg;
        }

        public String getMonth() {
            return month;
        }

        public long getPickups() {
            return pickups;
        }

        public BigDecimal getWeightKg() {
            return weightKg;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public BigDecimal getCo2SavedKg() {
            return co2SavedKg;
        }
    }
}
