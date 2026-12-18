package com.circulink.service;

import com.circulink.dto.AnalyticsResponse;
import com.circulink.dto.AnalyticsResponse.CategoryBreakdownDto;
import com.circulink.dto.AnalyticsResponse.MonthlyStatDto;
import com.circulink.enums.RequestStatus;
import com.circulink.model.PickupRequest;
import com.circulink.model.User;
import com.circulink.model.Wallet;
import com.circulink.repository.PickupRepository;
import com.circulink.repository.WalletRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    private final PickupRepository pickupRepository;
    private final WalletRepository walletRepository;
    private final UserService userService;

    public AnalyticsService(PickupRepository pickupRepository,
                            WalletRepository walletRepository,
                            UserService userService) {
        this.pickupRepository = pickupRepository;
        this.walletRepository = walletRepository;
        this.userService = userService;
    }

    public AnalyticsResponse getHouseholdAnalytics(String username) {
        User user = userService.getByUsername(username);
        List<PickupRequest> all = pickupRepository.findByHouseholdIdWithDetails(user.getId());
        Wallet wallet = walletRepository.findByUserId(user.getId()).orElse(null);
        return aggregateAnalytics(all, wallet, false);
    }

    public AnalyticsResponse getCollectorAnalytics(String username) {
        User user = userService.getByUsername(username);
        List<PickupRequest> all = pickupRepository.findByCollectorIdWithDetails(user.getId());
        Wallet wallet = walletRepository.findByUserId(user.getId()).orElse(null);
        return aggregateAnalytics(all, wallet, true);
    }

    private AnalyticsResponse aggregateAnalytics(List<PickupRequest> pickups, Wallet wallet, boolean isCollector) {
        List<PickupRequest> completed = pickups.stream()
                .filter(p -> p.getStatus() == RequestStatus.COMPLETED)
                .toList();

        long activeCount = pickups.stream()
                .filter(p -> p.getStatus() == RequestStatus.PENDING
                        || p.getStatus() == RequestStatus.ACCEPTED
                        || p.getStatus() == RequestStatus.PICKED_UP)
                .count();

        BigDecimal totalWeight = completed.stream()
                .map(p -> p.getActualWeightKg() != null ? p.getActualWeightKg() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCo2 = completed.stream()
                .map(p -> p.getCo2SavedKg() != null ? p.getCo2SavedKg() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalAmount = wallet != null ? wallet.getBalance() : completed.stream()
                .map(p -> p.getFinalPayout() != null ? p.getFinalPayout() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int rewardPoints = wallet != null ? wallet.getRewardPoints() : 0;

        Map<String, List<PickupRequest>> byCategory = completed.stream()
                .collect(Collectors.groupingBy(p -> p.getMaterial().getCategory().name()));

        List<CategoryBreakdownDto> categoryBreakdown = byCategory.entrySet().stream()
                .map(entry -> {
                    List<PickupRequest> group = entry.getValue();
                    BigDecimal w = group.stream()
                            .map(p -> p.getActualWeightKg() != null ? p.getActualWeightKg() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal v = group.stream()
                            .map(p -> computeAmountForRole(p, isCollector))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal co2 = group.stream()
                            .map(p -> p.getCo2SavedKg() != null ? p.getCo2SavedKg() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new CategoryBreakdownDto(entry.getKey(), group.size(), w, v, co2);
                })
                .sorted(Comparator.comparing(CategoryBreakdownDto::getWeightKg).reversed())
                .toList();

        Map<String, List<PickupRequest>> byMonth = completed.stream()
                .filter(p -> p.getCompletedAt() != null)
                .collect(Collectors.groupingBy(
                        p -> p.getCompletedAt().format(MONTH_FMT),
                        TreeMap::new,
                        Collectors.toList()));

        List<MonthlyStatDto> monthlyHistory = byMonth.entrySet().stream()
                .map(entry -> {
                    List<PickupRequest> group = entry.getValue();
                    BigDecimal w = group.stream()
                            .map(p -> p.getActualWeightKg() != null ? p.getActualWeightKg() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal v = group.stream()
                            .map(p -> computeAmountForRole(p, isCollector))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal co2 = group.stream()
                            .map(p -> p.getCo2SavedKg() != null ? p.getCo2SavedKg() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new MonthlyStatDto(entry.getKey(), group.size(), w, v, co2);
                })
                .toList();

        return new AnalyticsResponse(
                completed.size(),
                activeCount,
                totalWeight,
                totalAmount,
                rewardPoints,
                totalCo2,
                categoryBreakdown,
                monthlyHistory
        );
    }

    private BigDecimal computeAmountForRole(PickupRequest p, boolean isCollector) {
        BigDecimal payout = p.getFinalPayout() != null ? p.getFinalPayout() : BigDecimal.ZERO;
        if (!isCollector) {
            return payout;
        }
        return payout.multiply(new BigDecimal("0.20"));
    }
}
