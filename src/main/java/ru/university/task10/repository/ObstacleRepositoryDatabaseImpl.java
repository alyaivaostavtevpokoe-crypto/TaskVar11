package ru.university.task10.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import ru.university.task10.model.Obstacle;

@Repository
public class ObstacleRepositoryDatabaseImpl implements ObstacleRepository {

    private final JdbcTemplate db;

    private final RowMapper<Obstacle> mapper = (rs, rowNum) -> new Obstacle(
            rs.getInt("id"),
            rs.getInt("board_id"),
            rs.getString("type"),
            rs.getInt("x"),
            rs.getInt("y")
    );

    public ObstacleRepositoryDatabaseImpl(JdbcTemplate db) {
        this.db = db;
    }

    @Override
    public int create(int boardId, String type, int x, int y) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Тип препятствия не может быть пустым");
        }
        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("Координаты не могут быть отрицательными");
        }

        String sql = """
                INSERT INTO obstacles (board_id, type, x, y)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """;

        return db.queryForObject(sql, Integer.class, boardId, type, x, y);
    }

    @Override
    public ArrayList<Obstacle> getAllByBoardId(int boardId) {
        String sql = "SELECT * FROM obstacles WHERE board_id = ? ORDER BY id";
        List<Obstacle> obstacles = db.query(sql, mapper, boardId);
        return new ArrayList<>(obstacles);
    }

    @Override
    public boolean delete(int obstacleId) {
        String sql = "DELETE FROM obstacles WHERE id = ?";
        return db.update(sql, obstacleId) > 0;
    }
}
