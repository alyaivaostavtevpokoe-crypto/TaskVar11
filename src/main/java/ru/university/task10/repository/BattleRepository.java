package ru.university.task10.repository;

import java.util.ArrayList;
import ru.university.task10.model.Unit;
import ru.university.task10.model.Wall;

public interface BattleRepository {

    int getNextUnitId(int boardId);

    int getNextWallId(int boardId);

    ArrayList<Unit> getUnits(int boardId);

    ArrayList<Wall> getWalls(int boardId);

    Unit getUnit(int boardId, int id);

    void addUnit(int boardId, Unit unit);

    void updateUnit(int boardId, Unit unit);

    void addWall(int boardId, Wall wall);

    boolean removeUnit(int boardId, int id);

    boolean removeWall(int boardId, int id);
}
