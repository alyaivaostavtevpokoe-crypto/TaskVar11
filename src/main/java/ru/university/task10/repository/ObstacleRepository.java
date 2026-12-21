package ru.university.task10.repository;

import java.util.ArrayList;
import ru.university.task10.model.Obstacle;

public interface ObstacleRepository {

    int create(int boardId, String type, int x, int y);

    ArrayList<Obstacle> getAllByBoardId(int boardId);

    boolean delete(int obstacleId);
}
