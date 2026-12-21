package ru.university.task10.repository;

import java.util.ArrayList;
import ru.university.task10.model.Ship;

public interface ShipRepository {

    int create(int boardId, int size, int x, int y, String orientation);

    ArrayList<Ship> getAllByBoardId(int boardId);

    boolean updateSunk(int shipId, boolean sunk);

    boolean delete(int shipId);
}
