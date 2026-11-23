package ru.university.task10.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import javax.sql.DataSource;
import ru.university.task10.model.Ship;

public class ShipRepositoryDatabaseImpl implements ShipRepository {

    private final DataSource dataSource;

    public ShipRepositoryDatabaseImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void init() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS ships (" +
                "id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, " +
                "board_id INTEGER NOT NULL REFERENCES player_boards(id) ON DELETE CASCADE, " +
                "size INTEGER NOT NULL CHECK (size > 0), " +
                "x INTEGER NOT NULL CHECK (x >= 0), " +
                "y INTEGER NOT NULL CHECK (y >= 0), " +
                "orientation VARCHAR(10) NOT NULL CHECK (orientation IN ('HORIZONTAL', 'VERTICAL')), " +
                "sunk BOOLEAN NOT NULL DEFAULT FALSE)";

        try (Connection c = dataSource.getConnection();
             Statement s = c.createStatement()) {
            s.executeUpdate(sql);
        }
    }

    @Override
    public int create(int boardId, int size, int x, int y, String orientation)
            throws SQLException {

        if (size <= 0 || x < 0 || y < 0) {
            throw new IllegalArgumentException("Некорректные параметры корабля.");
        }

        if (!"HORIZONTAL".equals(orientation) && !"VERTICAL".equals(orientation)) {
            throw new IllegalArgumentException(
                    "Направление должно быть HORIZONTAL или VERTICAL.");
        }

        String sql = "INSERT INTO ships (board_id, size, x, y, orientation) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING id";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, boardId);
            p.setInt(2, size);
            p.setInt(3, x);
            p.setInt(4, y);
            p.setString(5, orientation);

            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return r.getInt("id");
                }
            }
        }

        throw new SQLException("Не удалось создать корабль.");
    }

    @Override
    public ArrayList<Ship> getAllByBoardId(int boardId) throws SQLException {
        ArrayList<Ship> ships = new ArrayList<>();

        String sql = "SELECT id, board_id, size, x, y, orientation, sunk " +
                "FROM ships WHERE board_id = ? ORDER BY id";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, boardId);

            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    ships.add(new Ship(
                            r.getInt("id"),
                            r.getInt("board_id"),
                            r.getInt("size"),
                            r.getInt("x"),
                            r.getInt("y"),
                            r.getString("orientation"),
                            r.getBoolean("sunk")
                    ));
                }
            }
        }

        return ships;
    }

    @Override
    public boolean updateSunk(int shipId, boolean sunk) throws SQLException {
        String sql = "UPDATE ships SET sunk = ? WHERE id = ?";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setBoolean(1, sunk);
            p.setInt(2, shipId);

            return p.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int shipId) throws SQLException {
        String sql = "DELETE FROM ships WHERE id = ?";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, shipId);
            return p.executeUpdate() > 0;
        }
    }
}