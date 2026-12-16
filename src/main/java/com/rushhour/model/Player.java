package com.rushhour.model;

/** The participant whose turn it is. */
public enum Player {
    HUMAN, MACHINE;

    /** Returns the other participant. */
    public Player other() {
        return this == HUMAN ? MACHINE : HUMAN;
    }
}
