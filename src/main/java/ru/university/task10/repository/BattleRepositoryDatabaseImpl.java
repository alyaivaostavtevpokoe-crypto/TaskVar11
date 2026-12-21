package ru.university.task10.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import ru.university.task10.model.Unit;
import ru.university.task10.model.Wall;

@Repository
public class BattleRepositoryDatabaseImpl implements BattleRepository {

    private static final RowMapper<Unit> UNIT_MAPPER = (row, number) ->
            new Unit(
                    row.getInt("id"),
                    row.getString("name"),
                    row.getInt("x"),
                    row.getInt("y"),
                    row.getInt("form"),
                    row.getInt("hp"),
                    row.getInt("speed"),
                    row.getInt("range_value"),
                    row.getInt("damage")
            );

    private static final RowMapper<Wall> WALL_MAPPER = (row, number) ->
            new Wall(
                    row.getInt("id"),
                    row.getString("name"),
                    row.getInt("x"),
                    row.getInt("y"),
                    row.getInt("form")
            );

    private final JdbcTemplate db;

    public BattleRepositoryDatabaseImpl(JdbcTemplate db) {
        this.db = db;
    }

    @Override
    public int getNextUnitId(int boardId) {
        return db.queryForObject(
                "SELECT COALESCE(MAX(id), 0) + 1 FROM battle_units WHERE board_id = ?",
                Integer.class,
                boardId
        );
    }

    @Override
    public int getNextWallId(int boardId) {
        return db.queryForObject(
                "SELECT COALESCE(MAX(id), 0) + 1 FROM battle_walls WHERE board_id = ?",
                Integer.class,
                boardId
        );
    }

    @Override
    public ArrayList<Unit> getUnits(int boardId) {
        List<Unit> units = db.query(
                "SELECT id, name, x, y, form, hp, speed, range_value, damage " +
                        "FROM battle_units WHERE board_id = ? ORDER BY id",
                UNIT_MAPPER,
                boardId
        );

        return new ArrayList<>(units);
    }

    @Override
    public ArrayList<Wall> getWalls(int boardId) {
        List<Wall> walls = db.query(
                "SELECT id, name, x, y, form " +
                        "FROM battle_walls WHERE board_id = ? ORDER BY id",
                WALL_MAPPER,
                boardId
        );

        return new ArrayList<>(walls);
    }

    @Override
    public Unit getUnit(int boardId, int id) {
        List<Unit> units = db.query(
                "SELECT id, name, x, y, form, hp, speed, range_value, damage " +
                        "FROM battle_units WHERE board_id = ? AND id = ?",
                UNIT_MAPPER,
                boardId,
                id
        );

        return units.isEmpty() ? null : units.get(0);
    }

    @Override
    public void addUnit(int boardId, Unit unit) {
        db.update(
                "INSERT INTO battle_units " +
                        "(board_id, id, name, x, y, form, hp, speed, range_value, damage) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                boardId,
                unit.getId(),
                unit.getName(),
                unit.getX(),
                unit.getY(),
                unit.getForm(),
                unit.getHp(),
                unit.getSpeed(),
                unit.getRange(),
                unit.getDamage()
        );
    }

    @Override
    public void updateUnit(int boardId, Unit unit) {
        db.update(
                "UPDATE battle_units SET " +
                        "name = ?, x = ?, y = ?, form = ?, hp = ?, speed = ?, " +
                        "range_value = ?, damage = ? " +
                        "WHERE board_id = ? AND id = ?",
                unit.getName(),
                unit.getX(),
                unit.getY(),
                unit.getForm(),
                unit.getHp(),
                unit.getSpeed(),
                unit.getRange(),
                unit.getDamage(),
                boardId,
                unit.getId()
        );
    }

    @Override
    public void addWall(int boardId, Wall wall) {
        db.update(
                "INSERT INTO battle_walls (board_id, id, name, x, y, form) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                boardId,
                wall.getId(),
                wall.getName(),
                wall.getX(),
                wall.getY(),
                wall.getForm()
        );
    }

    @Override
    public boolean removeUnit(int boardId, int id) {
        return db.update(
                "DELETE FROM battle_units WHERE board_id = ? AND id = ?",
                boardId,
                id
        ) > 0;
    }

    @Override
    public boolean removeWall(int boardId, int id) {
        return db.update(
                "DELETE FROM battle_walls WHERE board_id = ? AND id = ?",
                boardId,
                id
        ) > 0;
    }
}
