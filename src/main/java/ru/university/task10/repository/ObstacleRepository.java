package ru.university.task10.repository;

import java.sql.SQLException;
import java.util.ArrayList;
import ru.university.task10.model.Obstacle;

public interface ObstacleRepository {

    int create(int boardId, String type, int x, int y) throws SQLException;

    ArrayList<Obstacle> getAllByBoardId(int boardId) throws SQLException;

    boolean delete(int obstacleId) throws SQLException;
}
