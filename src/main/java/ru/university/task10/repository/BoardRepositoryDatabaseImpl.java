package ru.university.task10.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import ru.university.task10.model.Board;

@Repository
public class BoardRepositoryDatabaseImpl implements BoardRepository {

    private static final RowMapper<Board> BOARD_MAPPER = (row, number) ->
            new Board(
                    row.getInt("id"),
                    row.getInt("player_id"),
                    row.getInt("width"),
                    row.getInt("height")
            );

    private final JdbcTemplate db;

    public BoardRepositoryDatabaseImpl(JdbcTemplate db) {
        this.db = db;
    }

    @Override
    public int create(int playerId, int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                    "Размеры доски должны быть положительными."
            );
        }

        List<Integer> ids = db.queryForList(
                "INSERT INTO player_boards (player_id, width, height) " +
                        "VALUES (?, ?, ?) RETURNING id",
                Integer.class,
                playerId,
                width,
                height
        );

        return ids.get(0);
    }

    @Override
    public Board getByPlayerId(int playerId) {
        List<Board> boards = db.query(
                "SELECT id, player_id, width, height " +
                        "FROM player_boards WHERE player_id = ?",
                BOARD_MAPPER,
                playerId
        );

        return boards.isEmpty() ? null : boards.get(0);
    }

    @Override
    public boolean deleteByPlayerId(int playerId) {
        return db.update(
                "DELETE FROM player_boards WHERE player_id = ?",
                playerId
        ) > 0;
    }
}
