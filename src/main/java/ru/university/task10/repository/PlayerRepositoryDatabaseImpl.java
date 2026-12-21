package ru.university.task10.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.university.task10.model.Player;

@Repository
public class PlayerRepositoryDatabaseImpl implements PlayerRepository {
    private static final RowMapper<Player> PLAYER = (row, number) ->
            new Player(row.getInt("id"), row.getString("name"));

    private final JdbcTemplate db;

    public PlayerRepositoryDatabaseImpl(JdbcTemplate db) {
        this.db = db;
    }

    public ArrayList<Player> getAll() {
        return new ArrayList<>(db.query("SELECT id, name FROM players ORDER BY id", PLAYER));
    }

    public Player getById(int id) {
        List<Player> players = db.query("SELECT id, name FROM players WHERE id = ?", PLAYER, id);
        return players.isEmpty() ? null : players.get(0);
    }

    public int add(String name) {
        List<Integer> ids = db.queryForList(
                "INSERT INTO players(name) VALUES (?) ON CONFLICT DO NOTHING RETURNING id",
                Integer.class, name);
        return ids.isEmpty() ? -1 : ids.get(0);
    }

    public boolean rename(int id, String name) {
        try {
            return db.update("UPDATE players SET name = ? WHERE id = ?", name, id) > 0;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }

    public boolean delete(int id) {
        return db.update("DELETE FROM players WHERE id = ?", id) > 0;
    }
}
