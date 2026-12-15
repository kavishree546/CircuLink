package com.circulink.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallets", uniqueConstraints = {
        @UniqueConstraint(name = "uk_wallet_user", columnNames = "user_id")
})
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "reward_points", nullable = false)
    private int rewardPoints = 0;

    @Column(name = "total_co2_saved_kg", nullable = false, precision = 12, scale = 3)
    private BigDecimal totalCo2SavedKg = BigDecimal.ZERO;

    @Column(name = "total_recycled_kg", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalRecycledKg = BigDecimal.ZERO;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Wallet() {
    }

    public Wallet(User user) {
        this.user = user;
        this.balance = BigDecimal.ZERO;
        this.rewardPoints = 0;
        this.totalCo2SavedKg = BigDecimal.ZERO;
        this.totalRecycledKg = BigDecimal.ZERO;
    }

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void credit(BigDecimal amount, int points, BigDecimal weightKg, BigDecimal co2Kg) {
        if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
            this.balance = this.balance.add(amount);
        }
        if (points > 0) {
            this.rewardPoints += points;
        }
        if (weightKg != null && weightKg.compareTo(BigDecimal.ZERO) > 0) {
            this.totalRecycledKg = this.totalRecycledKg.add(weightKg);
        }
        if (co2Kg != null && co2Kg.compareTo(BigDecimal.ZERO) > 0) {
            this.totalCo2SavedKg = this.totalCo2SavedKg.add(co2Kg);
        }
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
}
