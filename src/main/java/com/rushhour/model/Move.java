package com.rushhour.model;

/** A signed slide of one vehicle; positive means right/down, negative left/up. */
public record Move(String vehicleId, int distance) {
    /** Validates a move description. */
    public Move {
        if (vehicleId == null || vehicleId.isBlank()) throw new IllegalArgumentException("Vehicle ID is required.");
        if (distance == 0) throw new IllegalArgumentException("Move distance cannot be zero.");
    }
}
