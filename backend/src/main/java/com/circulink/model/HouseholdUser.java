package com.circulink.model;

import com.circulink.enums.UserRole;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.util.List;

@Entity
@DiscriminatorValue("HOUSEHOLD")
public class HouseholdUser extends User {

    public HouseholdUser() {
        super();
    }

    public HouseholdUser(String username, String email, String passwordHash, String phone, String zone, String address) {
        super(username, email, passwordHash, phone, zone, address);
    }

    @Override
    public UserRole getUserRole() {
        return UserRole.HOUSEHOLD;
    }

    @Override
    public List<String> getCapabilities() {
        return List.of(
                "CREATE_PICKUP",
                "TRACK_PICKUP",
                "VIEW_WALLET",
                "VIEW_ECO_IMPACT",
                "MANAGE_SCHEDULE"
        );
    }

    @Override
    public BigDecimal calculatePlatformShareRate() {
        // Households receive 100% of verified material payout
        return BigDecimal.ONE;
    }
}
