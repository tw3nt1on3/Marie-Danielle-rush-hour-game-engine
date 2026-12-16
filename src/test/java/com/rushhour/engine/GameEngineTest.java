package com.rushhour.engine;

import com.rushhour.editor.DefaultBoards;
import com.rushhour.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the core movement and victory rules. */
class GameEngineTest {
    private final GameEngine engine = new GameEngine();

    /** A vehicle can move into empty cells. */
    @Test void allowsMoveIntoEmptyCells() {
        Board b = new Board(4, 6);
        b.addVehicle(new Vehicle("C", 1, 0, 2, Orientation.HORIZONTAL, false, false));
        assertTrue(engine.applyMove(b, new Move("C", 2), Player.HUMAN));
        assertEquals(2, b.getVehicle("C").getCol());
    }

    /** A vehicle cannot move through another vehicle. */
    @Test void rejectsMoveThroughObstacle() {
        Board b = new Board(4, 6);
        b.addVehicle(new Vehicle("C", 1, 0, 2, Orientation.HORIZONTAL, false, false));
        b.addVehicle(new Vehicle("D", 1, 3, 2, Orientation.HORIZONTAL, false, false));
        assertFalse(engine.applyMove(b, new Move("C", 3), Player.HUMAN));
        assertEquals(0, b.getVehicle("C").getCol());
    }

    /** A vehicle cannot move beyond the board edge unless it is exiting through its own gate. */
    @Test void rejectsOrdinaryVehicleLeavingBoard() {
        Board b = new Board(4, 6);
        b.addVehicle(new Vehicle("C", 1, 3, 2, Orientation.HORIZONTAL, false, false));
        assertFalse(engine.applyMove(b, new Move("C", 2), Player.HUMAN));
    }

    /** A vehicle cannot rotate because moves preserve its orientation. */
    @Test void orientationNeverChanges() {
        Board b = new Board(4, 6);
        b.addVehicle(new Vehicle("C", 0, 1, 2, Orientation.VERTICAL, false, false));
        assertTrue(engine.applyMove(b, new Move("C", 1), Player.HUMAN));
        assertEquals(Orientation.VERTICAL, b.getVehicle("C").getOrientation());
    }

    /** Hero A can leave through the right edge on the human turn. */
    @Test void humanHeroCanExitRight() {
        Board b = new Board(4, 6);
        b.addVehicle(new Vehicle("A", 1, 3, 2, Orientation.HORIZONTAL, true, false));
        b.addVehicle(new Vehicle("B", 3, 0, 2, Orientation.HORIZONTAL, false, true));
        assertTrue(engine.applyMove(b, new Move("A", 2), Player.HUMAN));
        assertEquals(Player.HUMAN, engine.winner(b));
    }

    /** Hero B can leave through the left edge on the machine turn. */
    @Test void machineHeroCanExitLeft() {
        Board b = new Board(4, 6);
        b.addVehicle(new Vehicle("A", 1, 0, 2, Orientation.HORIZONTAL, true, false));
        b.addVehicle(new Vehicle("B", 3, 2, 2, Orientation.HORIZONTAL, false, true));
        assertTrue(engine.applyMove(b, new Move("B", -3), Player.MACHINE));
        assertEquals(Player.MACHINE, engine.winner(b));
    }

    /** The supplied default board is valid and contains both heroes. */
    @Test void defaultBoardHasBothHeroes() {
        Board b = DefaultBoards.create();
        assertNotNull(b.findHeroA());
        assertNotNull(b.findHeroB());
        assertEquals(6, b.getRows());
        assertEquals(12, b.getCols());
    }
}
