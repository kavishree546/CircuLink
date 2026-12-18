package com.circulink.service;

import com.circulink.dto.WalletResponse;
import com.circulink.dto.WalletTransactionDto;
import com.circulink.enums.TransactionType;
import com.circulink.exception.ResourceNotFoundException;
import com.circulink.model.*;
import com.circulink.repository.WalletRepository;
import com.circulink.repository.WalletTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final UserService userService;
    private final AuditService auditService;

    public WalletService(WalletRepository walletRepository,
                         WalletTransactionRepository transactionRepository,
                         UserService userService,
                         AuditService auditService) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.userService = userService;
        this.auditService = auditService;
    }

    @Transactional
    public Wallet getOrCreateWallet(User user) {
        return walletRepository.findByUserId(user.getId())
                .orElseGet(() -> walletRepository.save(new Wallet(user)));
    }

    public WalletResponse getWalletResponse(String username) {
        User user = userService.getByUsername(username);
        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user: " + username));

        List<WalletTransactionDto> txs = transactionRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId())
                .stream()
                .map(tx -> new WalletTransactionDto(
                        tx.getId(),
                        tx.getPickupRequest() != null ? tx.getPickupRequest().getId() : null,
                        tx.getTransactionType(),
                        tx.getAmount(),
                        tx.getPointsDelta(),
                        tx.getDescription(),
                        tx.getCreatedAt()))
                .toList();

        return new WalletResponse(
                wallet.getId(),
                wallet.getBalance(),
                wallet.getRewardPoints(),
                wallet.getTotalCo2SavedKg(),
                wallet.getTotalRecycledKg(),
                wallet.getUpdatedAt(),
                txs
        );
    }

    @Transactional
    public int creditForCompletedPickup(PickupRequest pickup, BigDecimal finalPayout,
                                        BigDecimal actualWeightKg, BigDecimal co2SavedKg) {
        HouseholdUser household = pickup.getHousehold();
        CollectorUser collector = pickup.getCollector();

        int rewardPoints = Math.max(1, finalPayout.divide(BigDecimal.TEN, 0, RoundingMode.FLOOR).intValue());

        Wallet householdWallet = getOrCreateWallet(household);
        householdWallet.credit(finalPayout, rewardPoints, actualWeightKg, co2SavedKg);
        walletRepository.save(householdWallet);

        transactionRepository.save(new WalletTransaction(
                householdWallet,
                pickup,
                TransactionType.PAYOUT_CREDIT,
                finalPayout,
                rewardPoints,
                "Payout & eco-rewards for Pickup #" + pickup.getId() + " (" + pickup.getMaterial().getName() + ")"
        ));

        auditService.log(household.getId(), "WALLET_CREDITED", "Wallet", householdWallet.getId(),
                "Credited Rs." + finalPayout + " and " + rewardPoints + " pts for pickup #" + pickup.getId());

        if (collector != null) {
            BigDecimal collectorCommission = finalPayout
                    .multiply(collector.calculatePlatformShareRate())
                    .setScale(2, RoundingMode.HALF_UP);
            int collectorPoints = Math.max(1, rewardPoints / 2);

            Wallet collectorWallet = getOrCreateWallet(collector);
            collectorWallet.credit(collectorCommission, collectorPoints, actualWeightKg, co2SavedKg);
            walletRepository.save(collectorWallet);

            transactionRepository.save(new WalletTransaction(
                    collectorWallet,
                    pickup,
                    TransactionType.COLLECTOR_EARNING,
                    collectorCommission,
                    collectorPoints,
                    "Collector service earning for Pickup #" + pickup.getId()
            ));

            auditService.log(collector.getId(), "COLLECTOR_EARNING_CREDITED", "Wallet", collectorWallet.getId(),
                    "Credited collector earning Rs." + collectorCommission + " for pickup #" + pickup.getId());
        }

        return rewardPoints;
    }
}
