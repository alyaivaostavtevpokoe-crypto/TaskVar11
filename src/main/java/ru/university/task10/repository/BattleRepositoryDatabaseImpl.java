package ru.university.task10.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import javax.sql.DataSource;
import ru.university.task10.model.Unit;
import ru.university.task10.model.Wall;

public class BattleRepositoryDatabaseImpl implements BattleRepository {

    private final DataSource dataSource;
    private final int boardId;
    private final ArrayList<Unit> units = new ArrayList<>();
    private final ArrayList<Wall> walls = new ArrayList<>();

    public BattleRepositoryDatabaseImpl(DataSource dataSource, int boardId) throws SQLException {
        this.dataSource = dataSource;
        this.boardId = boardId;
        init();
        load();
    }

    private void init() throws SQLException {
        try (Connection c = dataSource.getConnection();
             Statement s = c.createStatement()) {

            s.executeUpdate("CREATE TABLE IF NOT EXISTS battle_units (" +
                    "board_id INTEGER NOT NULL REFERENCES player_boards(id) ON DELETE CASCADE, " +
                    "id INTEGER NOT NULL, " +
                    "name VARCHAR(80) NOT NULL, " +
                    "x INTEGER NOT NULL, " +
                    "y INTEGER NOT NULL, " +
                    "form INTEGER NOT NULL, " +
                    "hp INTEGER NOT NULL, " +
                    "speed INTEGER NOT NULL, " +
                    "range_value INTEGER NOT NULL, " +
                    "damage INTEGER NOT NULL, " +
                    "PRIMARY KEY (board_id, id))");

            s.executeUpdate("CREATE TABLE IF NOT EXISTS battle_walls (" +
                    "board_id INTEGER NOT NULL REFERENCES player_boards(id) ON DELETE CASCADE, " +
                    "id INTEGER NOT NULL, " +
                    "name VARCHAR(80) NOT NULL, " +
                    "x INTEGER NOT NULL, " +
                    "y INTEGER NOT NULL, " +
                    "form INTEGER NOT NULL, " +
                    "PRIMARY KEY (board_id, id))");
        }
    }

    private void load() throws SQLException {
        try (Connection c = dataSource.getConnection()) {

            try (PreparedStatement p = c.prepareStatement(
                    "SELECT * FROM battle_units WHERE board_id = ? ORDER BY id")) {
                p.setInt(1, boardId);

                try (ResultSet r = p.executeQuery()) {
                    while (r.next()) {
                        units.add(new Unit(
                                r.getInt("id"),
                                r.getString("name"),
                                r.getInt("x"),
                                r.getInt("y"),
                                r.getInt("form"),
                                r.getInt("hp"),
                                r.getInt("speed"),
                                r.getInt("range_value"),
                                r.getInt("damage")
                        ));
                    }
                }
            }

            try (PreparedStatement p = c.prepareStatement(
                    "SELECT * FROM battle_walls WHERE board_id = ? ORDER BY id")) {
                p.setInt(1, boardId);

                try (ResultSet r = p.executeQuery()) {
                    while (r.next()) {
                        walls.add(new Wall(
                                r.getInt("id"),
                                r.getString("name"),
                                r.getInt("x"),
                                r.getInt("y"),
                                r.getInt("form")
                        ));
                    }
                }
            }
        }
    }

    public int getNextUnitId() {
        return units.stream().mapToInt(Unit::getId).max().orElse(0) + 1;
    }

    public int getNextWallId() {
        return walls.stream().mapToInt(Wall::getId).max().orElse(0) + 1;
    }

    @Override
    public ArrayList<Unit> getUnits() {
        return new ArrayList<>(units);
    }

    @Override
    public ArrayList<Wall> getWalls() {
        return new ArrayList<>(walls);
    }

    @Override
    public Unit getUnit(int id) {
        for (Unit u : units) {
            if (u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    @Override
    public void addUnit(Unit u) {
        String sql = "INSERT INTO battle_units " +
                "(board_id, id, name, x, y, form, hp, speed, range_value, damage) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, boardId);
            p.setInt(2, u.getId());
            p.setString(3, u.getName());
            p.setInt(4, u.getX());
            p.setInt(5, u.getY());
            p.setInt(6, u.getForm());
            p.setInt(7, u.getHp());
            p.setInt(8, u.getSpeed());
            p.setInt(9, u.getRange());
            p.setInt(10, u.getDamage());

            p.executeUpdate();
            units.add(u);

        } catch (SQLException e) {
            throw new RuntimeException("Не удалось сохранить юнит", e);
        }
    }

    @Override
    public void updateUnit(Unit u) {
        String sql = "UPDATE battle_units SET x = ?, y = ?, hp = ? " +
                "WHERE board_id = ? AND id = ?";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, u.getX());
            p.setInt(2, u.getY());
            p.setInt(3, u.getHp());
            p.setInt(4, boardId);
            p.setInt(5, u.getId());

            p.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Не удалось обновить юнит", e);
        }
    }

    @Override
    public void addWall(Wall w) {
        String sql = "INSERT INTO battle_walls " +
                "(board_id, id, name, x, y, form) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, boardId);
            p.setInt(2, w.getId());
            p.setString(3, w.getName());
            p.setInt(4, w.getX());
            p.setInt(5, w.getY());
            p.setInt(6, w.getForm());

            p.executeUpdate();
            walls.add(w);

        } catch (SQLException e) {
            throw new RuntimeException("Не удалось сохранить препятствие", e);
        }
    }

    @Override
    public boolean removeUnit(int id) {
        String sql = "DELETE FROM battle_units WHERE board_id = ? AND id = ?";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, boardId);
            p.setInt(2, id);

            if (p.executeUpdate() == 0) {
                return false;
            }

            units.removeIf(u -> u.getId() == id);
            return true;

        } catch (SQLException e) {
            throw new RuntimeException("Не удалось удалить юнит", e);
        }
    }

    @Override
    public boolean removeWall(int id) {
        String sql = "DELETE FROM battle_walls WHERE board_id = ? AND id = ?";

        try (Connection c = dataSource.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, boardId);
            p.setInt(2, id);

            if (p.executeUpdate() == 0) {
                return false;
            }

            walls.removeIf(w -> w.getId() == id);
            return true;

        } catch (SQLException e) {
            throw new RuntimeException("Не удалось удалить препятствие", e);
        }
    }
}