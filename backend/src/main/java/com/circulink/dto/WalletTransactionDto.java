package com.circulink.dto;

import com.circulink.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WalletTransactionDto {

    private Long id;
    private Long pickupRequestId;
    private TransactionType transactionType;
    private BigDecimal amount;
    private int pointsDelta;
    private String description;
    private LocalDateTime createdAt;

    public WalletTransactionDto(Long id, Long pickupRequestId, TransactionType transactionType,
                                BigDecimal amount, int pointsDelta, String description, LocalDateTime createdAt) {
        this.id = id;
        this.pickupRequestId = pickupRequestId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.pointsDelta = pointsDelta;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getPickupRequestId() {
        return pickupRequestId;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public int getPointsDelta() {
        return pointsDelta;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
