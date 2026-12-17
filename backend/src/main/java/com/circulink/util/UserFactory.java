package com.circulink.util;

import com.circulink.dto.RegisterRequest;
import com.circulink.enums.UserRole;
import com.circulink.model.CollectorUser;
import com.circulink.model.HouseholdUser;
import com.circulink.model.User;

/**
 * Factory Pattern for instantiating the appropriate User subclass based on UserRole.
 */
public final class UserFactory {

    private UserFactory() {
    }

    public static User createUser(RegisterRequest request, String encodedPassword) {
        if (request.getRole() == UserRole.COLLECTOR) {
            return new CollectorUser(
                    request.getUsername().trim(),
                    request.getEmail().trim().toLowerCase(),
                    encodedPassword,
                    request.getPhone().trim(),
                    request.getZone(),
                    request.getAddress(),
                    request.getVehicleNumber()
            );
        }
        return new HouseholdUser(
                request.getUsername().trim(),
                request.getEmail().trim().toLowerCase(),
                encodedPassword,
                request.getPhone().trim(),
                request.getZone(),
                request.getAddress()
        );
    }
}
