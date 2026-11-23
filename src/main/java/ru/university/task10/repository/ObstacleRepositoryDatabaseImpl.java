package ru.university.task10.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import javax.sql.DataSource;
import ru.university.task10.model.Obstacle;

public class ObstacleRepositoryDatabaseImpl implements ObstacleRepository {

    private final DataSource dataSource;

    public ObstacleRepositoryDatabaseImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void init() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS obstacles (" +
                "id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, " +
                "board_id INTEGER NOT NULL REFERENCES player_boards(id) ON DELETE CASCADE, " +
                "type VARCHAR(50) NOT NULL, " +
                "x INTEGER NOT NULL CHECK (x >= 0), " +
                "y INTEGER NOT NULL CHECK (y >= 0), " +
                "UNIQUE (board_id, x, y))";

        try (Connection c = dataSource.getConnection();
             Statement s = c.createStatement()) {
            s.executeUpdate(sql);
        }
    }

    @Override
    public int create(int boardId, String type, int x, int y) throws SQLException {
        if (type == null || type.isBlank() || x < 0 || y < 0) {
            throw new IllegalArgumentException("Некорректные параметры препятствия.");
        }

        String sql = "INSERT INTO obstacles (board_id, type, x, y) " +
                "VALUES (?, ?, ?, ?) RETURNING id";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, boardId);
            p.setString(2, type);
            p.setInt(3, x);
            p.setInt(4, y);

            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return r.getInt("id");
                }
            }
        }

        throw new SQLException("Не удалось создать препятствие.");
    }

    @Override
    public ArrayList<Obstacle> getAllByBoardId(int boardId) throws SQLException {
        ArrayList<Obstacle> obstacles = new ArrayList<>();

        String sql = "SELECT id, board_id, type, x, y " +
                "FROM obstacles WHERE board_id = ? ORDER BY id";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, boardId);

            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    obstacles.add(new Obstacle(
                            r.getInt("id"),
                            r.getInt("board_id"),
                            r.getString("type"),
                            r.getInt("x"),
                            r.getInt("y")
                    ));
                }
            }
        }

        return obstacles;
    }

    @Override
    public boolean delete(int obstacleId) throws SQLException {
        String sql = "DELETE FROM obstacles WHERE id = ?";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, obstacleId);
            return p.executeUpdate() > 0;
        }
    }
}
