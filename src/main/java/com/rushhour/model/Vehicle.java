package com.rushhour.model;

import java.util.Objects;

/**
 * A vehicle occupies consecutive cells on one fixed axis.
 * For horizontal vehicles row is fixed and column is the leftmost cell.
 * For vertical vehicles column is fixed and row is the topmost cell.
 */
public final class Vehicle {
    private final String id;
    private final int row;
    private final int col;
    private final int length;
    private final Orientation orientation;
    private final boolean heroA;
    private final boolean heroB;

    /**
     * Creates a vehicle.
     * @param id unique vehicle identifier
     * @param row topmost/only row, zero-based
     * @param col leftmost/only column, zero-based
     * @param length number of cells occupied
     * @param orientation fixed direction of travel
     * @param heroA whether this is the human player's hero
     * @param heroB whether this is the machine player's hero
     */
    public Vehicle(String id, int row, int col, int length, Orientation orientation,
                   boolean heroA, boolean heroB) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Vehicle ID cannot be empty.");
        if (row < 0 || col < 0) throw new IllegalArgumentException("Vehicle position cannot be negative.");
        if (length < 2) throw new IllegalArgumentException("Vehicle length must be at least 2.");
        if (orientation == null) throw new IllegalArgumentException("Orientation is required.");
        if (heroA && heroB) throw new IllegalArgumentException("A vehicle cannot be both heroes.");
        this.id = id;
        this.row = row;
        this.col = col;
        this.length = length;
        this.orientation = orientation;
        this.heroA = heroA;
        this.heroB = heroB;
    }

    /** Returns the vehicle identifier. */
    public String getId() { return id; }
    /** Returns the zero-based row. */
    public int getRow() { return row; }
    /** Returns the zero-based column. */
    public int getCol() { return col; }
    /** Returns the vehicle length. */
    public int getLength() { return length; }
    /** Returns the fixed orientation. */
    public Orientation getOrientation() { return orientation; }
    /** Returns whether this is Hero A. */
    public boolean isHeroA() { return heroA; }
    /** Returns whether this is Hero B. */
    public boolean isHeroB() { return heroB; }

    /** Creates a copy positioned after a legal slide. */
    public Vehicle movedBy(int signedDistance) {
        return orientation == Orientation.HORIZONTAL
                ? new Vehicle(id, row, col + signedDistance, length, orientation, heroA, heroB)
                : new Vehicle(id, row + signedDistance, col, length, orientation, heroA, heroB);
    }

    /** Returns whether this vehicle occupies the specified cell. */
    public boolean occupies(int r, int c) {
        if (orientation == Orientation.HORIZONTAL) {
            return r == row && c >= col && c < col + length;
        }
        return c == col && r >= row && r < row + length;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Vehicle v)) return false;
        return id.equals(v.id) && row == v.row && col == v.col && length == v.length
                && orientation == v.orientation && heroA == v.heroA && heroB == v.heroB;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, row, col, length, orientation, heroA, heroB);
    }
}
