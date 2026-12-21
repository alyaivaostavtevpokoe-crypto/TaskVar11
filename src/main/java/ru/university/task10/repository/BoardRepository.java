package ru.university.task10.repository;

import ru.university.task10.model.Board;

public interface BoardRepository {

    int create(int playerId, int width, int height);

    Board getByPlayerId(int playerId);

    boolean deleteByPlayerId(int playerId);
}
