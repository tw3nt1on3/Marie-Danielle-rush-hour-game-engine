package com.rushhour.engine;

import com.rushhour.model.*;
import java.util.*;

/** Implements Rush Hour movement rules and legal one-turn successor generation. */
public class GameEngine {
    /** Attempts to apply a move. Returns false without changing the board when invalid. */
    public boolean applyMove(Board board, Move move, Player activePlayer) {
        Vehicle vehicle = board.getVehicle(move.vehicleId());
        if (vehicle == null) return false;
        Vehicle moved;
        try {
            moved = vehicle.movedBy(move.distance());
        } catch (IllegalArgumentException ex) {
            return false;
        }

        boolean exitingA = vehicle.isHeroA() && activePlayer == Player.HUMAN
                && vehicle.getOrientation() == Orientation.HORIZONTAL
                && move.distance() > 0 && moved.getCol() + moved.getLength() == board.getCols() + 1;
        boolean exitingB = vehicle.isHeroB() && activePlayer == Player.MACHINE
                && vehicle.getOrientation() == Orientation.HORIZONTAL
                && move.distance() < 0 && moved.getCol() == -1;

        if (exitingA || exitingB) {
            if (!pathIsClear(board, vehicle, move.distance(), true)) return false;
            board.removeVehicle(vehicle.getId());
            return true;
        }

        if (!board.fits(moved)) return false;
        if (!pathIsClear(board, vehicle, move.distance(), false)) return false;
        board.removeVehicle(vehicle.getId());
        try {
            board.addVehicle(moved);
            return true;
        } catch (IllegalArgumentException ex) {
            board.addVehicle(vehicle);
            return false;
        }
    }

    /** Checks every newly entered cell along a slide, including an exit cell if requested. */
    private boolean pathIsClear(Board board, Vehicle vehicle, int distance, boolean exiting) {
        int sign = Integer.signum(distance);
        int steps = Math.abs(distance);
        for (int step = 1; step <= steps; step++) {
            int leading;
            if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
                leading = sign > 0 ? vehicle.getCol() + vehicle.getLength() - 1 + step
                                   : vehicle.getCol() - step;
                int r = vehicle.getRow();
                if (leading < 0 || leading >= board.getCols()) {
                    if (exiting && step == steps) continue;
                    return false;
                }
                Vehicle blocker = board.vehicleAt(r, leading);
                if (blocker != null && !blocker.getId().equals(vehicle.getId())) return false;
            } else {
                leading = sign > 0 ? vehicle.getRow() + vehicle.getLength() - 1 + step
                                   : vehicle.getRow() - step;
                int c = vehicle.getCol();
                if (leading < 0 || leading >= board.getRows()) return false;
                Vehicle blocker = board.vehicleAt(leading, c);
                if (blocker != null && !blocker.getId().equals(vehicle.getId())) return false;
            }
        }
        return true;
    }

    /** Generates all legal single-vehicle slides for the active player. */
    public List<Move> legalMoves(Board board, Player player) {
        List<Move> moves = new ArrayList<>();
        for (Vehicle v : board.getVehicles()) {
            for (int d = -Math.max(board.getRows(), board.getCols()); d <= Math.max(board.getRows(), board.getCols()); d++) {
                if (d == 0) continue;
                Board copy = board.copy();
                if (applyMove(copy, new Move(v.getId(), d), player)) moves.add(new Move(v.getId(), d));
            }
        }
        return moves;
    }

    /** Returns the winning participant, or null if the game is not over. */
    public Player winner(Board board) {
        if (board.findHeroA() == null) return Player.HUMAN;
        if (board.findHeroB() == null) return Player.MACHINE;
        return null;
    }
}
