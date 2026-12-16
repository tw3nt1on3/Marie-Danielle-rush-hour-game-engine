package com.rushhour.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests board validation. */
class BoardTest {
    /** Board dimensions must be positive. */
    @Test void rejectsNonPositiveDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new Board(0, 6));
    }

    /** Two vehicles cannot occupy the same cell. */
    @Test void rejectsOverlappingVehicles() {
        Board b = new Board(5, 5);
        b.addVehicle(new Vehicle("A", 1, 1, 2, Orientation.HORIZONTAL, false, false));
        assertThrows(IllegalArgumentException.class,
                () -> b.addVehicle(new Vehicle("B", 1, 2, 2, Orientation.VERTICAL, false, false)));
    }

    /** Vehicles cannot be created beyond the board edge. */
    @Test void rejectsVehicleOutsideBoard() {
        Board b = new Board(4, 4);
        assertThrows(IllegalArgumentException.class,
                () -> b.addVehicle(new Vehicle("A", 0, 3, 2, Orientation.HORIZONTAL, false, false)));
    }

    /** Vehicle identifiers must be unique. */
    @Test void rejectsDuplicateIds() {
        Board b = new Board(4, 4);
        b.addVehicle(new Vehicle("A", 0, 0, 2, Orientation.HORIZONTAL, false, false));
        assertThrows(IllegalArgumentException.class,
                () -> b.addVehicle(new Vehicle("A", 2, 0, 2, Orientation.HORIZONTAL, false, false)));
    }
}
