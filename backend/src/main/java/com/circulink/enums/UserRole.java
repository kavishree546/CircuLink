package com.circulink.enums;

public enum UserRole {
    HOUSEHOLD("Household Recycler"),
    COLLECTOR("Material Collector");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
