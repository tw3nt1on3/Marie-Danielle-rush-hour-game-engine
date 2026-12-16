package com.rushhour.cli;

import com.rushhour.ai.MachinePlayer;
import com.rushhour.database.BoardRepository;
import com.rushhour.editor.*;
import com.rushhour.engine.GameEngine;
import com.rushhour.logging.GameLogger;
import com.rushhour.model.*;
import java.sql.SQLException;
import java.util.Scanner;

/** Runs the text-based menus for editing, saving and playing Rush Hour. */
public class CommandLineInterface {
    private final Scanner scanner = new Scanner(System.in);
    private final GameEngine engine = new GameEngine();
    private final BoardRepository repository = new BoardRepository("rush-hour.db");
    private final GameLogger logger = new GameLogger();
    private Board board = DefaultBoards.create();

    /** Starts the main command loop. */
    public void run() {
        try { repository.initialize(); }
        catch (SQLException ex) { System.out.println("Database warning: " + ex.getMessage()); }
        System.out.println("Welcome to Two-Player Rush Hour!");
        boolean running = true;
        while (running) {
            System.out.println("\n1. Show board\n2. Edit board\n3. Save board\n4. Load board\n5. Play game\n0. Exit");
            System.out.print("Choice: ");
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> System.out.println(board.render());
                    case "2" -> editBoard();
                    case "3" -> saveBoard();
                    case "4" -> loadBoard();
                    case "5" -> playGame();
                    case "0" -> running = false;
                    default -> System.out.println("Unknown option.");
                }
            } catch (Exception ex) {
                System.out.println("Operation failed: " + ex.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    /** Runs the board editor commands until the user returns to the main menu. */
    private void editBoard() {
        BoardEditor editor = new BoardEditor(board);
        boolean editing = true;
        while (editing) {
            System.out.println("\nCurrent board:\n" + board.render());
            System.out.println("a) Add vehicle  r) Remove vehicle  q) Back");
            System.out.print("Editor command: ");
            String command = scanner.nextLine().trim().toLowerCase();
            try {
                if (command.equals("a")) {
                    System.out.print("ID (one character recommended): "); String id = scanner.nextLine().trim();
                    System.out.print("Row (1-based): "); int row = Integer.parseInt(scanner.nextLine()) - 1;
                    System.out.print("Column (1-based): "); int col = Integer.parseInt(scanner.nextLine()) - 1;
                    System.out.print("Length (2 or 3): "); int length = Integer.parseInt(scanner.nextLine());
                    System.out.print("Orientation (H/V): "); String o = scanner.nextLine().trim().toUpperCase();
                    System.out.print("Hero (A/B/N): "); String hero = scanner.nextLine().trim().toUpperCase();
                    editor.add(id, row, col, length, o.equals("H") ? Orientation.HORIZONTAL : Orientation.VERTICAL,
                            hero.equals("A"), hero.equals("B"));
                    System.out.println("Vehicle added.");
                } else if (command.equals("r")) {
                    System.out.print("Vehicle ID: ");
                    System.out.println(editor.remove(scanner.nextLine().trim()) ? "Removed." : "Vehicle not found.");
                } else if (command.equals("q")) editing = false;
                else System.out.println("Unknown command.");
            } catch (RuntimeException ex) { System.out.println("Invalid vehicle: " + ex.getMessage()); }
        }
    }

    /** Saves the current board under a user-provided name. */
    private void saveBoard() throws SQLException {
        System.out.print("Board name: ");
        repository.save(scanner.nextLine().trim(), board);
        System.out.println("Board saved to rush-hour.db.");
    }

    /** Loads a previously saved board by name. */
    private void loadBoard() throws SQLException {
        System.out.print("Board name: ");
        Board loaded = repository.load(scanner.nextLine().trim());
        if (loaded == null) System.out.println("No board found.");
        else { board = loaded; System.out.println("Board loaded."); }
    }

    /** Runs one complete human-versus-machine game. */
    private void playGame() throws SQLException {
        if (board.findHeroA() == null || board.findHeroB() == null) {
            System.out.println("The board must contain both Hero A and Hero B."); return;
        }
        Board gameBoard = board.copy();
        MachinePlayer machine = new MachinePlayer(engine);
        long gameId = repository.startGame();
        logger.info("New game started.");
        Player current = Player.HUMAN;
        while (engine.winner(gameBoard) == null) {
            System.out.println("\n" + gameBoard.render());
            if (current == Player.HUMAN) {
                System.out.println("Your turn. Enter vehicle ID and signed distance (right/down positive, left/up negative).");
                System.out.print("Vehicle ID (or 'q' to quit): ");
                String id = scanner.nextLine().trim();
                if (id.equalsIgnoreCase("q")) { repository.finishGame(gameId, "ABANDONED"); return; }
                System.out.print("Distance: ");
                int distance;
                try { distance = Integer.parseInt(scanner.nextLine().trim()); }
                catch (NumberFormatException ex) { System.out.println("Enter a whole number."); continue; }
                Move move;
                try { move = new Move(id, distance); }
                catch (IllegalArgumentException ex) { System.out.println(ex.getMessage()); continue; }
                if (!engine.applyMove(gameBoard, move, Player.HUMAN)) {
                    System.out.println("Invalid move. Try again."); continue;
                }
                repository.logMove(gameId, Player.HUMAN, move);
                logger.info("Human moved " + id + " by " + distance + ".");
            } else {
                Move move = machine.play(gameBoard);
                if (move == null) {
                    System.out.println("Machine has no legal moves. Human wins by immobilization.");
                    repository.finishGame(gameId, "HUMAN_WINS_NO_MACHINE_MOVES");
                    return;
                }
                repository.logMove(gameId, Player.MACHINE, move);
                logger.info("Machine moved " + move.vehicleId() + " by " + move.distance() + ".");
                System.out.println("Machine moved " + move.vehicleId() + " by " + move.distance() + ".");
            }
            current = current.other();
        }
        Player winner = engine.winner(gameBoard);
        String result = winner == Player.HUMAN ? "HUMAN_WINS" : "MACHINE_WINS";
        repository.finishGame(gameId, result);
        logger.info(result);
        System.out.println("\n" + gameBoard.render());
        System.out.println(winner == Player.HUMAN ? "You win!" : "Machine wins!");
    }
}
