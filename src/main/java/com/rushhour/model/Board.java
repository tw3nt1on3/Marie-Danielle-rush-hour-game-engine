package com.rushhour.model;

import java.util.*;

/** A rectangular Rush Hour board and the vehicles currently on it. */
public class Board {
    private final int rows;
    private final int cols;
    private final LinkedHashMap<String, Vehicle> vehicles;

    /** Creates an empty board with positive dimensions. */
    public Board(int rows, int cols) {
        if (rows <= 0 || cols <= 0) throw new IllegalArgumentException("Board dimensions must be positive.");
        this.rows = rows;
        this.cols = cols;
        this.vehicles = new LinkedHashMap<>();
    }

    /** Returns the number of rows. */
    public int getRows() { return rows; }
    /** Returns the number of columns. */
    public int getCols() { return cols; }
    /** Returns an unmodifiable view of the vehicles. */
    public Collection<Vehicle> getVehicles() { return Collections.unmodifiableCollection(vehicles.values()); }
    /** Returns a vehicle by ID, or null if absent. */
    public Vehicle getVehicle(String id) { return vehicles.get(id); }

    /** Adds a vehicle if its ID is unique, it fits, and it does not overlap. */
    public void addVehicle(Vehicle vehicle) {
        Objects.requireNonNull(vehicle, "Vehicle is required.");
        if (vehicles.containsKey(vehicle.getId())) throw new IllegalArgumentException("Duplicate vehicle ID: " + vehicle.getId());
        if (!fits(vehicle)) throw new IllegalArgumentException("Vehicle is outside the board: " + vehicle.getId());
        for (Vehicle existing : vehicles.values()) {
            if (overlaps(vehicle, existing)) throw new IllegalArgumentException("Vehicle overlaps " + existing.getId());
        }
        if (vehicle.isHeroA() && findHeroA() != null) throw new IllegalArgumentException("Hero A already exists.");
        if (vehicle.isHeroB() && findHeroB() != null) throw new IllegalArgumentException("Hero B already exists.");
        vehicles.put(vehicle.getId(), vehicle);
    }

    /** Removes a vehicle by ID and returns whether one existed. */
    public boolean removeVehicle(String id) { return vehicles.remove(id) != null; }

    /** Returns a deep logical copy of this board. */
    public Board copy() {
        Board copy = new Board(rows, cols);
        for (Vehicle v : vehicles.values()) copy.vehicles.put(v.getId(), v);
        return copy;
    }

    /** Replaces all vehicles with those from another board of the same size. */
    public void replaceWith(Board other) {
        if (rows != other.rows || cols != other.cols) throw new IllegalArgumentException("Board dimensions differ.");
        vehicles.clear();
        for (Vehicle v : other.vehicles.values()) vehicles.put(v.getId(), v);
    }

    /** Returns Hero A, or null if it is not configured. */
    public Vehicle findHeroA() { return vehicles.values().stream().filter(Vehicle::isHeroA).findFirst().orElse(null); }
    /** Returns Hero B, or null if it is not configured. */
    public Vehicle findHeroB() { return vehicles.values().stream().filter(Vehicle::isHeroB).findFirst().orElse(null); }

    /** Returns whether a vehicle's occupied cells are within board boundaries. */
    public boolean fits(Vehicle v) {
        return v.getRow() >= 0 && v.getCol() >= 0
                && (v.getOrientation() == Orientation.HORIZONTAL
                    ? v.getRow() < rows && v.getCol() + v.getLength() <= cols
                    : v.getCol() < cols && v.getRow() + v.getLength() <= rows);
    }

    /** Returns whether two vehicles share at least one cell. */
    public static boolean overlaps(Vehicle a, Vehicle b) {
        for (int r = 0; r < 1000; r++) {
            // The direct interval check avoids dependence on board dimensions.
            if (a.getOrientation() == Orientation.HORIZONTAL && b.getOrientation() == Orientation.HORIZONTAL) {
                if (a.getRow() == b.getRow() && a.getCol() < b.getCol() + b.getLength()
                        && b.getCol() < a.getCol() + a.getLength()) return true;
            } else if (a.getOrientation() == Orientation.VERTICAL && b.getOrientation() == Orientation.VERTICAL) {
                if (a.getCol() == b.getCol() && a.getRow() < b.getRow() + b.getLength()
                        && b.getRow() < a.getRow() + a.getLength()) return true;
            } else {
                Vehicle h = a.getOrientation() == Orientation.HORIZONTAL ? a : b;
                Vehicle v = a.getOrientation() == Orientation.VERTICAL ? a : b;
                if (v.getCol() >= h.getCol() && v.getCol() < h.getCol() + h.getLength()
                        && h.getRow() >= v.getRow() && h.getRow() < v.getRow() + v.getLength()) return true;
            }
            break;
        }
        return false;
    }

    /** Returns the vehicle occupying a cell, or null if the cell is empty. */
    public Vehicle vehicleAt(int row, int col) {
        for (Vehicle v : vehicles.values()) if (v.occupies(row, col)) return v;
        return null;
    }

    /** Returns an ASCII rendering of the board. */
    public String render() {
        StringBuilder out = new StringBuilder("    ");
        for (int c = 0; c < cols; c++) out.append((char) ('a' + c)).append(' ');
        out.append('\n');
        for (int r = 0; r < rows; r++) {
            out.append(String.format("%2d  ", r + 1));
            for (int c = 0; c < cols; c++) {
                Vehicle v = vehicleAt(r, c);
                out.append(v == null ? ". " : v.getId().charAt(0) + " ");
            }
            out.append('\n');
        }
        return out.toString();
    }

    /** Returns a stable textual representation used to compare board states. */
    public String stateKey() {
        StringBuilder s = new StringBuilder(rows + "x" + cols + "|");
        vehicles.values().stream().sorted(Comparator.comparing(Vehicle::getId)).forEach(v ->
                s.append(v.getId()).append(':').append(v.getRow()).append(',').append(v.getCol())
                        .append(',').append(v.getLength()).append(',').append(v.getOrientation())
                        .append(',').append(v.isHeroA()).append(',').append(v.isHeroB()).append(';'));
        return s.toString();
    }
}
