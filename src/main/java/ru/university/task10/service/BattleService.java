package ru.university.task10.service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;
import ru.university.task10.model.Unit;
import ru.university.task10.model.Wall;
import ru.university.task10.repository.BattleRepository;

import java.util.ArrayList;

@Service
@SessionScope
public class BattleService {

    private final BattleRepository repo;

    // Пока используется доска с ID 1.
    // Позже будем устанавливать ID доски выбранного игрока.
    private int boardId = 1;

    private int width = 10;
    private int height = 10;

    private final int[] vx = {0, 0, 1, 0, -1, 1, 1, -1, -1};
    private final int[] vy = {0, -1, 0, 1, 0, -1, 1, 1, -1};

    public BattleService(BattleRepository repo) {
        this.repo = repo;
    }

    public void setBoardId(int boardId) {
        if (boardId <= 0) {
            throw new IllegalArgumentException("Некорректный ID доски");
        }
        this.boardId = boardId;
    }

    public int getBoardId() {
        return boardId;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public ArrayList<Unit> getUnits() {
        return repo.getUnits(boardId);
    }

    public ArrayList<Wall> getWalls() {
        return repo.getWalls(boardId);
    }

    public int addUnit(String name, int x, int y, int form,
                       int hp, int speed, int range, int damage) {

        if (name == null || name.trim().isEmpty()
                || hp < 1 || speed < 0 || range < 1 || damage < 1
                || !free(x, y, form, 0)) {
            return -1;
        }

        int id = repo.getNextUnitId(boardId);

        Unit unit = new Unit(
                id, name.trim(), x, y, form, hp, speed, range, damage
        );

        repo.addUnit(boardId, unit);

        return id;
    }

    public int addWall(String name, int x, int y, int form) {

        if (name == null || name.trim().isEmpty()
                || !free(x, y, form, 0)) {
            return -1;
        }

        int id = repo.getNextWallId(boardId);

        Wall wall = new Wall(id, name.trim(), x, y, form);

        repo.addWall(boardId, wall);

        return id;
    }

    public boolean removeUnit(int id) {
        return repo.removeUnit(boardId, id);
    }

    public boolean removeWall(int id) {
        return repo.removeWall(boardId, id);
    }

    public boolean move(int id, int dir, int steps) {

        Unit unit = repo.getUnit(boardId, id);

        if (unit == null || dir < 1 || dir > 8
                || steps < 1 || steps > unit.getSpeed()) {
            return false;
        }

        int x = unit.getX();
        int y = unit.getY();

        for (int i = 0; i < steps; i++) {
            x += vx[dir];
            y += vy[dir];

            if (!free(x, y, unit.getForm(), id)) {
                return false;
            }
        }

        unit.setPos(x, y);

        // Сохраняем новое положение в репозитории.
        repo.updateUnit(boardId, unit);

        return true;
    }

    public String shoot(int id, int dir) {

        Unit unit = repo.getUnit(boardId, id);

        if (unit == null || dir < 1 || dir > 8) {
            return "неверный номер юнита или направление";
        }

        int[][] form = shape(unit.getForm());

        int x = unit.getX();
        int y = unit.getY();
        int best = -100;

        for (int[] cell : form) {
            int n = cell[0] * vx[dir] + cell[1] * vy[dir];

            if (n > best) {
                best = n;
                x = unit.getX() + cell[0];
                y = unit.getY() + cell[1];
            }
        }

        for (int i = 0; i < unit.getRange(); i++) {

            x += vx[dir];
            y += vy[dir];

            if (x < 0 || y < 0 || x >= width || y >= height) {
                break;
            }

            Wall wall = wallAt(x, y);

            if (wall != null) {
                return "снаряд попал в препятствие " + wall.getName();
            }

            Unit other = unitAt(x, y);

            if (other != null) {

                other.hit(unit.getDamage());

                if (other.getHp() <= 0) {
                    repo.removeUnit(boardId, other.getId());
                    return "юнит " + other.getName() + " уничтожен";
                }

                // Сохраняем изменившееся здоровье.
                repo.updateUnit(boardId, other);

                return "попадание в " + other.getName()
                        + ", осталось здоровья: " + other.getHp();
            }
        }

        return "никого не задело";
    }

    public String cell(int x, int y) {

        Unit unit = unitAt(x, y);

        if (unit != null) {
            return "U" + unit.getId();
        }

        Wall wall = wallAt(x, y);

        if (wall != null) {
            return "B" + wall.getId();
        }

        return ".";
    }

    private boolean free(int x, int y, int form, int ignore) {

        int[][] cells = shape(form);

        if (cells == null) {
            return false;
        }

        for (int[] cell : cells) {

            int xx = x + cell[0];
            int yy = y + cell[1];

            if (xx < 0 || yy < 0 || xx >= width || yy >= height
                    || wallAt(xx, yy) != null) {
                return false;
            }

            Unit unit = unitAt(xx, yy);

            if (unit != null && unit.getId() != ignore) {
                return false;
            }
        }

        return true;
    }

    private Unit unitAt(int x, int y) {

        for (Unit unit : repo.getUnits(boardId)) {

            if (hasCell(
                    unit.getX(), unit.getY(), unit.getForm(), x, y
            )) {
                return unit;
            }
        }

        return null;
    }

    private Wall wallAt(int x, int y) {

        for (Wall wall : repo.getWalls(boardId)) {

            if (hasCell(
                    wall.getX(), wall.getY(), wall.getForm(), x, y
            )) {
                return wall;
            }
        }

        return null;
    }

    private boolean hasCell(int x, int y, int form, int xx, int yy) {

        int[][] cells = shape(form);

        if (cells == null) {
            return false;
        }

        for (int[] cell : cells) {

            if (x + cell[0] == xx && y + cell[1] == yy) {
                return true;
            }
        }

        return false;
    }

    private int[][] shape(int form) {

        if (form == 1) {
            return new int[][]{{0, 0}};
        }

        if (form == 2) {
            return new int[][]{{0, 0}, {1, 0}};
        }

        if (form == 3) {
            return new int[][]{{0, 0}, {0, 1}};
        }

        if (form == 4) {
            return new int[][]{
                    {0, 0}, {1, 0}, {0, 1}, {1, 1}
            };
        }

        if (form == 5) {
            return new int[][]{
                    {0, 0}, {0, 1}, {1, 1}
            };
        }

        return null;
    }
}
