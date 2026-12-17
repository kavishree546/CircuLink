package com.circulink.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class WalletResponse {

    private Long walletId;
    private BigDecimal balance;
    private int rewardPoints;
    private BigDecimal totalCo2SavedKg;
    private BigDecimal totalRecycledKg;
    private LocalDateTime updatedAt;
    private List<WalletTransactionDto> recentTransactions;

    public WalletResponse(Long walletId, BigDecimal balance, int rewardPoints,
                          BigDecimal totalCo2SavedKg, BigDecimal totalRecycledKg,
                          LocalDateTime updatedAt, List<WalletTransactionDto> recentTransactions) {
        this.walletId = walletId;
        this.balance = balance;
        this.rewardPoints = rewardPoints;
        this.totalCo2SavedKg = totalCo2SavedKg;
        this.totalRecycledKg = totalRecycledKg;
        this.updatedAt = updatedAt;
        this.recentTransactions = recentTransactions;
    }

    public Long getWalletId() {
        return walletId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public int getRewardPoints() {
        return rewardPoints;
    }

    public BigDecimal getTotalCo2SavedKg() {
        return totalCo2SavedKg;
    }

    public BigDecimal getTotalRecycledKg() {
        return totalRecycledKg;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<WalletTransactionDto> getRecentTransactions() {
        return recentTransactions;
    }
}
