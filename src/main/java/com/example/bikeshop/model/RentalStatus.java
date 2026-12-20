package com.example.bikeshop.model;

public enum RentalStatus {
    PENDING, APPROVED, RETURNED, CANCELLED;

    /** Allowed life cycle: PENDING -> APPROVED/CANCELLED, APPROVED -> RETURNED/CANCELLED. */
    public boolean canTransitionTo(RentalStatus next) {
        return switch (this) {
            case PENDING -> next == APPROVED || next == CANCELLED;
            case APPROVED -> next == RETURNED || next == CANCELLED;
            default -> false;
        };
    }

    /** Bikes go back to stock when a rental ends without being active. */
    public boolean releasesStock() {
        return this == RETURNED || this == CANCELLED;
    }
}
