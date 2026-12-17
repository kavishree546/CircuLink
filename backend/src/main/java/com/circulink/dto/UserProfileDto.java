package com.circulink.dto;

import com.circulink.enums.UserRole;

import java.time.LocalDateTime;
import java.util.List;

public class UserProfileDto {

    private Long id;
    private String username;
    private String email;
    private UserRole role;
    private String phone;
    private String zone;
    private String address;
    private String vehicleNumber;
    private List<String> capabilities;
    private LocalDateTime createdAt;

    public UserProfileDto(Long id, String username, String email, UserRole role, String phone,
                          String zone, String address, String vehicleNumber,
                          List<String> capabilities, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.phone = phone;
        this.zone = zone;
        this.address = address;
        this.vehicleNumber = vehicleNumber;
        this.capabilities = capabilities;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public String getPhone() {
        return phone;
    }

    public String getZone() {
        return zone;
    }

    public String getAddress() {
        return address;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public List<String> getCapabilities() {
        return capabilities;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
