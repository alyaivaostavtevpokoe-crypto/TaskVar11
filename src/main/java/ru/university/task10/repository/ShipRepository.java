package ru.university.task10.repository;

import java.sql.SQLException;
import java.util.ArrayList;
import ru.university.task10.model.Ship;

public interface ShipRepository {

    int create(int boardId, int size, int x, int y, String orientation)
            throws SQLException;

    ArrayList<Ship> getAllByBoardId(int boardId) throws SQLException;

    boolean updateSunk(int shipId, boolean sunk) throws SQLException;

    boolean delete(int shipId) throws SQLException;
}
