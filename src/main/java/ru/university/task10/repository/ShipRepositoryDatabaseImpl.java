package ru.university.task10.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import ru.university.task10.model.Ship;

@Repository
public class ShipRepositoryDatabaseImpl implements ShipRepository {

    private final JdbcTemplate db;

    private final RowMapper<Ship> mapper = (rs, rowNum) -> new Ship(
            rs.getInt("id"),
            rs.getInt("board_id"),
            rs.getInt("size"),
            rs.getInt("x"),
            rs.getInt("y"),
            rs.getString("orientation"),
            rs.getBoolean("sunk")
    );

    public ShipRepositoryDatabaseImpl(JdbcTemplate db) {
        this.db = db;
    }

    @Override
    public int create(int boardId, int size, int x, int y, String orientation) {
        if (size <= 0) {
            throw new IllegalArgumentException("Размер корабля должен быть положительным");
        }
        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("Координаты не могут быть отрицательными");
        }
        if (!"HORIZONTAL".equals(orientation) && !"VERTICAL".equals(orientation)) {
            throw new IllegalArgumentException("Некорректная ориентация корабля");
        }

        String sql = """
                INSERT INTO ships (board_id, size, x, y, orientation)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        return db.queryForObject(sql, Integer.class,
                boardId, size, x, y, orientation);
    }

    @Override
    public ArrayList<Ship> getAllByBoardId(int boardId) {
        String sql = "SELECT * FROM ships WHERE board_id = ? ORDER BY id";
        List<Ship> ships = db.query(sql, mapper, boardId);
        return new ArrayList<>(ships);
    }

    @Override
    public boolean updateSunk(int shipId, boolean sunk) {
        String sql = "UPDATE ships SET sunk = ? WHERE id = ?";
        return db.update(sql, sunk, shipId) > 0;
    }

    @Override
    public boolean delete(int shipId) {
        String sql = "DELETE FROM ships WHERE id = ?";
        return db.update(sql, shipId) > 0;
    }
}
