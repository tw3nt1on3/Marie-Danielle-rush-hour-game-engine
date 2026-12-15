# Two-Player Rush Hour

A Java command-line implementation of a two-player Rush Hour game.

## Requirements
- JDK 21
- Maven 3.8+

## Run
```bash
mvn test
mvn package
mvn exec:java -Dexec.mainClass="com.rushhour.Main"
```

If the `exec:java` command is unavailable, run:
```bash
mvn compile
java -cp target/classes com.rushhour.Main
```
The SQLite JDBC dependency is needed at runtime, so the easiest launch is through an IDE or by adding the dependency to the runtime classpath. The project can also be launched from VS Code using the Java extension pack.

## Rules implemented
- Rectangular grid with horizontal and vertical vehicles.
- Vehicles have a fixed orientation and length.
- A move slides one vehicle along its axis by a signed number of cells.
- A move is rejected if it leaves the board, overlaps another vehicle, or passes through an occupied cell.
- Human plays first. On the machine turn, all valid one-move successor states are generated and one is selected uniformly at random.
- Human wins by moving Hero A through the right edge; machine wins by moving Hero B through the left edge.
- Both players may move any vehicle, but only the active player's own hero can trigger that player's exit.
- Boards can be edited, saved to SQLite, and loaded again.

## Default board
The application starts with a 6 x 12 example board. Use the editor menu to add or remove vehicles and save your layout.

## Project layout
- `model`: board, vehicle, orientation, move and player types
- `engine`: game rules and legal move generation
- `ai`: random machine opponent
- `editor`: board editing and default layout
- `database`: SQLite persistence
- `logging`: game event log
- `cli`: terminal interface
