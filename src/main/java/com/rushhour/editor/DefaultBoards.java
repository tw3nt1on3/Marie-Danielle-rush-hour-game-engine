package com.rushhour.editor;

import com.rushhour.model.*;

/** Supplies the built-in fallback board. */
public final class DefaultBoards {
    private DefaultBoards() { }

    /** Creates the default 6 x 12 board with two heroes and neutral vehicles. */
    public static Board create() {
        Board b = new Board(6, 12);
        b.addVehicle(new Vehicle("A", 1, 0, 2, Orientation.HORIZONTAL, true, false));
        b.addVehicle(new Vehicle("B", 4, 10, 2, Orientation.HORIZONTAL, false, true));
        b.addVehicle(new Vehicle("C", 0, 3, 2, Orientation.VERTICAL, false, false));
        b.addVehicle(new Vehicle("D", 2, 5, 3, Orientation.HORIZONTAL, false, false));
        b.addVehicle(new Vehicle("E", 0, 8, 2, Orientation.VERTICAL, false, false));
        b.addVehicle(new Vehicle("F", 4, 2, 2, Orientation.VERTICAL, false, false));
        b.addVehicle(new Vehicle("G", 5, 6, 2, Orientation.HORIZONTAL, false, false));
        return b;
    }
}
