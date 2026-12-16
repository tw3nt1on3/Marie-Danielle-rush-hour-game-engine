package com.rushhour.database;

import com.rushhour.model.*;
import java.sql.*;

/** Stores and retrieves board layouts in a local SQLite database. */
public class BoardRepository {
    private final String url;

    /** Creates a repository for the specified SQLite database file. */
    public BoardRepository(String databaseFile) {
        this.url = "jdbc:sqlite:" + databaseFile;
    }

    /** Creates the required database tables if they do not exist. */
    public void initialize() throws SQLException {
        try (Connection c = DriverManager.getConnection(url); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS boards (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL, rows INTEGER NOT NULL, cols INTEGER NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS vehicles (board_id INTEGER NOT NULL, vehicle_id TEXT NOT NULL, row_num INTEGER NOT NULL, col_num INTEGER NOT NULL, length INTEGER NOT NULL, orientation TEXT NOT NULL, hero_a INTEGER NOT NULL, hero_b INTEGER NOT NULL, PRIMARY KEY(board_id, vehicle_id), FOREIGN KEY(board_id) REFERENCES boards(id) ON DELETE CASCADE)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS games (id INTEGER PRIMARY KEY AUTOINCREMENT, started_at TEXT NOT NULL, result TEXT NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS moves (id INTEGER PRIMARY KEY AUTOINCREMENT, game_id INTEGER NOT NULL, player TEXT NOT NULL, vehicle_id TEXT NOT NULL, distance INTEGER NOT NULL, created_at TEXT NOT NULL)");
        }
    }

    /** Saves a board, replacing an existing board with the same name. */
    public void save(String name, Board board) throws SQLException {
        try (Connection c = DriverManager.getConnection(url)) {
            c.setAutoCommit(false);
            try {
                long boardId;
                try (PreparedStatement find = c.prepareStatement("SELECT id FROM boards WHERE name=?")) {
                    find.setString(1, name);
                    try (ResultSet rs = find.executeQuery()) {
                        if (rs.next()) {
                            boardId = rs.getLong(1);
                            try (PreparedStatement del = c.prepareStatement("DELETE FROM vehicles WHERE board_id=?")) {
                                del.setLong(1, boardId); del.executeUpdate();
                            }
                            try (PreparedStatement upd = c.prepareStatement("UPDATE boards SET rows=?, cols=? WHERE id=?")) {
                                upd.setInt(1, board.getRows()); upd.setInt(2, board.getCols()); upd.setLong(3, boardId); upd.executeUpdate();
                            }
                        } else {
                            try (PreparedStatement ins = c.prepareStatement("INSERT INTO boards(name,rows,cols) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                                ins.setString(1, name); ins.setInt(2, board.getRows()); ins.setInt(3, board.getCols()); ins.executeUpdate();
                                try (ResultSet keys = ins.getGeneratedKeys()) { boardId = keys.next() ? keys.getLong(1) : -1; }
                            }
                        }
                    }
                }
                try (PreparedStatement p = c.prepareStatement("INSERT INTO vehicles VALUES(?,?,?,?,?,?,?,?)")) {
                    for (Vehicle v : board.getVehicles()) {
                        p.setLong(1, boardId); p.setString(2, v.getId()); p.setInt(3, v.getRow()); p.setInt(4, v.getCol());
                        p.setInt(5, v.getLength()); p.setString(6, v.getOrientation().name());
                        p.setInt(7, v.isHeroA() ? 1 : 0); p.setInt(8, v.isHeroB() ? 1 : 0); p.addBatch();
                    }
                    p.executeBatch();
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback(); throw ex;
            }
        }
    }

    /** Loads a board by name, or returns null when no saved board has that name. */
    public Board load(String name) throws SQLException {
        try (Connection c = DriverManager.getConnection(url);
             PreparedStatement p = c.prepareStatement("SELECT id,rows,cols FROM boards WHERE name=?")) {
            p.setString(1, name);
            try (ResultSet rs = p.executeQuery()) {
                if (!rs.next()) return null;
                long id = rs.getLong("id");
                Board board = new Board(rs.getInt("rows"), rs.getInt("cols"));
                try (PreparedStatement vq = c.prepareStatement("SELECT * FROM vehicles WHERE board_id=? ORDER BY vehicle_id")) {
                    vq.setLong(1, id);
                    try (ResultSet vr = vq.executeQuery()) {
                        while (vr.next()) {
                            board.addVehicle(new Vehicle(vr.getString("vehicle_id"), vr.getInt("row_num"), vr.getInt("col_num"),
                                    vr.getInt("length"), Orientation.valueOf(vr.getString("orientation")),
                                    vr.getInt("hero_a") == 1, vr.getInt("hero_b") == 1));
                        }
                    }
                }
                return board;
            }
        }
    }

    /** Inserts a game move into the history table. */
    public void logMove(long gameId, Player player, Move move) throws SQLException {
        try (Connection c = DriverManager.getConnection(url);
             PreparedStatement p = c.prepareStatement("INSERT INTO moves(game_id,player,vehicle_id,distance,created_at) VALUES(?,?,?,?,?)")) {
            p.setLong(1, gameId); p.setString(2, player.name()); p.setString(3, move.vehicleId());
            p.setInt(4, move.distance()); p.setString(5, java.time.Instant.now().toString()); p.executeUpdate();
        }
    }

    /** Creates a game history record and returns its generated ID. */
    public long startGame() throws SQLException {
        try (Connection c = DriverManager.getConnection(url);
             PreparedStatement p = c.prepareStatement("INSERT INTO games(started_at,result) VALUES(?,?)", Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, java.time.Instant.now().toString()); p.setString(2, "IN_PROGRESS"); p.executeUpdate();
            try (ResultSet rs = p.getGeneratedKeys()) { return rs.next() ? rs.getLong(1) : -1; }
        }
    }

    /** Updates the final game result. */
    public void finishGame(long gameId, String result) throws SQLException {
        try (Connection c = DriverManager.getConnection(url);
             PreparedStatement p = c.prepareStatement("UPDATE games SET result=? WHERE id=?")) {
            p.setString(1, result); p.setLong(2, gameId); p.executeUpdate();
        }
    }
}
