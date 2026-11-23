package ru.university.task10.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;
import ru.university.task10.model.Board;

public class BoardRepositoryDatabaseImpl implements BoardRepository {

    private final DataSource dataSource;

    public BoardRepositoryDatabaseImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public int create(int playerId, int width, int height) throws SQLException {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Размеры доски должны быть положительными.");
        }

        String sql = "INSERT INTO player_boards (player_id, width, height) " +
                "VALUES (?, ?, ?) RETURNING id";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, playerId);
            p.setInt(2, width);
            p.setInt(3, height);

            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return r.getInt("id");
                }
            }
        }

        throw new SQLException("Не удалось создать доску.");
    }

    @Override
    public Board getByPlayerId(int playerId) throws SQLException {
        String sql = "SELECT id, player_id, width, height " +
                "FROM player_boards WHERE player_id = ?";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, playerId);

            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return new Board(
                            r.getInt("id"),
                            r.getInt("player_id"),
                            r.getInt("width"),
                            r.getInt("height")
                    );
                }
            }
        }

        return null;
    }

    @Override
    public boolean deleteByPlayerId(int playerId) throws SQLException {
        String sql = "DELETE FROM player_boards WHERE player_id = ?";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, playerId);
            return p.executeUpdate() > 0;
        }
    }
}