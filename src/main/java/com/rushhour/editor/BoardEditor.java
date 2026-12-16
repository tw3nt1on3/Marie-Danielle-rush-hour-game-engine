package com.rushhour.editor;

import com.rushhour.model.*;

/** Provides basic operations used by the command-line board editor. */
public class BoardEditor {
    private final Board board;

    /** Creates an editor for the supplied board. */
    public BoardEditor(Board board) { this.board = board; }

    /** Adds a vehicle to the board after validating its placement. */
    public void add(String id, int row, int col, int length, Orientation orientation, boolean heroA, boolean heroB) {
        board.addVehicle(new Vehicle(id, row, col, length, orientation, heroA, heroB));
    }

    /** Removes a vehicle by identifier. */
    public boolean remove(String id) { return board.removeVehicle(id); }

    /** Returns the board being edited. */
    public Board getBoard() { return board; }
}
