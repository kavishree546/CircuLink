package com.circulink.model;

import com.circulink.enums.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.util.List;

@Entity
@DiscriminatorValue("COLLECTOR")
public class CollectorUser extends User {

    @Column(name = "vehicle_number", length = 40)
    private String vehicleNumber;

    public CollectorUser() {
        super();
    }

    public CollectorUser(String username, String email, String passwordHash, String phone,
                         String zone, String address, String vehicleNumber) {
        super(username, email, passwordHash, phone, zone, address);
        this.vehicleNumber = vehicleNumber;
    }

    @Override
    public UserRole getUserRole() {
        return UserRole.COLLECTOR;
    }

    @Override
    public List<String> getCapabilities() {
        return List.of(
                "VIEW_PRIORITY_QUEUE",
                "ACCEPT_PICKUP",
                "COMPLETE_PICKUP",
                "MANAGE_SCHEDULE",
                "VIEW_EARNINGS"
        );
    }

    @Override
    public BigDecimal calculatePlatformShareRate() {
        // Collectors earn a 20% service commission on top of verified material value
        return new BigDecimal("0.20");
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }
}
