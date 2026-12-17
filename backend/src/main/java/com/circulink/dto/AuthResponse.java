package com.circulink.dto;

import com.circulink.enums.UserRole;

import java.util.List;

public class AuthResponse {

    private String token;
    private String tokenType = "Bearer";
    private Long userId;
    private String username;
    private String email;
    private UserRole role;
    private String zone;
    private List<String> capabilities;

    public AuthResponse(String token, Long userId, String username, String email,
                        UserRole role, String zone, List<String> capabilities) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.role = role;
        this.zone = zone;
        this.capabilities = capabilities;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Long getUserId() {
        return userId;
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

    public String getZone() {
        return zone;
    }

    public List<String> getCapabilities() {
        return capabilities;
    }
}
