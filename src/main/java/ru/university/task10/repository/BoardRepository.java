package ru.university.task10.repository;

import java.sql.SQLException;
import ru.university.task10.model.Board;

public interface BoardRepository {

    int create(int playerId, int width, int height) throws SQLException;

    Board getByPlayerId(int playerId) throws SQLException;

    boolean deleteByPlayerId(int playerId) throws SQLException;
}