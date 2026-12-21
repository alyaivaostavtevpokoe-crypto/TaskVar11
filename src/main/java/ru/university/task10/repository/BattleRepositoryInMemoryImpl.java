package ru.university.task10.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import ru.university.task10.model.Unit;
import ru.university.task10.model.Wall;

public class BattleRepositoryInMemoryImpl implements BattleRepository {

    private final Map<Integer, ArrayList<Unit>> units = new HashMap<>();
    private final Map<Integer, ArrayList<Wall>> walls = new HashMap<>();

    @Override
    public int getNextUnitId(int boardId) {
        return getUnits(boardId).stream()
                .mapToInt(Unit::getId)
                .max()
                .orElse(0) + 1;
    }

    @Override
    public int getNextWallId(int boardId) {
        return getWalls(boardId).stream()
                .mapToInt(Wall::getId)
                .max()
                .orElse(0) + 1;
    }

    @Override
    public ArrayList<Unit> getUnits(int boardId) {
        return new ArrayList<>(
                units.getOrDefault(boardId, new ArrayList<>())
        );
    }

    @Override
    public ArrayList<Wall> getWalls(int boardId) {
        return new ArrayList<>(
                walls.getOrDefault(boardId, new ArrayList<>())
        );
    }

    @Override
    public Unit getUnit(int boardId, int id) {
        for (Unit unit : getUnits(boardId)) {
            if (unit.getId() == id) {
                return unit;
            }
        }
        return null;
    }

    @Override
    public void addUnit(int boardId, Unit unit) {
        units.computeIfAbsent(boardId, key -> new ArrayList<>())
                .add(unit);
    }

    @Override
    public void updateUnit(int boardId, Unit unit) {
        // Объект изменяется по ссылке в списке.
    }

    @Override
    public void addWall(int boardId, Wall wall) {
        walls.computeIfAbsent(boardId, key -> new ArrayList<>())
                .add(wall);
    }

    @Override
    public boolean removeUnit(int boardId, int id) {
        return units.getOrDefault(boardId, new ArrayList<>())
                .removeIf(unit -> unit.getId() == id);
    }

    @Override
    public boolean removeWall(int boardId, int id) {
        return walls.getOrDefault(boardId, new ArrayList<>())
                .removeIf(wall -> wall.getId() == id);
    }
}
