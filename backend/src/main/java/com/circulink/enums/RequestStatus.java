package com.circulink.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Represents the lifecycle states of a PickupRequest.
 * Encapsulates allowed state transitions (State Pattern).
 */
public enum RequestStatus {
    PENDING,
    ACCEPTED,
    PICKED_UP,
    COMPLETED,
    CANCELLED,
    EXPIRED;

    private Set<RequestStatus> allowedNextStates() {
        return switch (this) {
            case PENDING -> EnumSet.of(ACCEPTED, CANCELLED, EXPIRED);
            case ACCEPTED -> EnumSet.of(PICKED_UP, PENDING, CANCELLED);
            case PICKED_UP -> EnumSet.of(COMPLETED);
            case COMPLETED, CANCELLED, EXPIRED -> EnumSet.noneOf(RequestStatus.class);
        };
    }

    public boolean canTransitionTo(RequestStatus target) {
        return target != null && allowedNextStates().contains(target);
    }

    public Set<RequestStatus> getAllowedTransitions() {
        return allowedNextStates();
    }
}
