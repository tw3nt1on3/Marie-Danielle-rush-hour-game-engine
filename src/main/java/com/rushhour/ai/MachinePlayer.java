package com.rushhour.ai;

import com.rushhour.engine.GameEngine;
import com.rushhour.model.*;
import java.util.List;
import java.util.Random;

/** Machine opponent that chooses uniformly from all legal one-move options. */
public class MachinePlayer {
    private final GameEngine engine;
    private final Random random;

    /** Creates a machine player with a new random generator. */
    public MachinePlayer(GameEngine engine) {
        this(engine, new Random());
    }

    /** Creates a machine player with an injectable random generator, useful for tests. */
    public MachinePlayer(GameEngine engine, Random random) {
        this.engine = engine;
        this.random = random;
    }

    /** Selects and applies one uniformly random legal machine move; returns null if none exist. */
    public Move play(Board board) {
        List<Move> moves = engine.legalMoves(board, Player.MACHINE);
        if (moves.isEmpty()) return null;
        Move chosen = moves.get(random.nextInt(moves.size()));
        engine.applyMove(board, chosen, Player.MACHINE);
        return chosen;
    }
}
