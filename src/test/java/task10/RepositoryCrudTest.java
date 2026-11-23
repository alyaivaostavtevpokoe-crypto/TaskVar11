package ru.university.task10;

import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import ru.university.task10.repository.PlayerRepositoryDatabaseImpl;
import ru.university.task10.repository.BoardRepositoryDatabaseImpl;
import ru.university.task10.repository.ShipRepositoryDatabaseImpl;
import ru.university.task10.repository.ObstacleRepositoryDatabaseImpl;
import ru.university.task10.model.Board;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.*;

public class RepositoryCrudTest {

    @Test
    public void boardShipAndObstacleCrudWorks() throws Exception {
        String url = System.getenv("TEST_DB_URL");
        assumeTrue(url != null && !url.isEmpty());

        PGSimpleDataSource ds = new PGSimpleDataSource();
        ds.setUrl(url);
        ds.setUser(env("TEST_DB_USER", "postgres"));
        ds.setPassword(env("TEST_DB_PASSWORD", ""));

        PlayerRepositoryDatabaseImpl playerRepo = new PlayerRepositoryDatabaseImpl(ds);
        BoardRepositoryDatabaseImpl boardRepo = new BoardRepositoryDatabaseImpl(ds);
        ShipRepositoryDatabaseImpl shipRepo = new ShipRepositoryDatabaseImpl(ds);
        ObstacleRepositoryDatabaseImpl obstacleRepo = new ObstacleRepositoryDatabaseImpl(ds);

        playerRepo.init();
        shipRepo.init();
        obstacleRepo.init();

        String playerName = "crud_test_" + System.nanoTime();
        int playerId = playerRepo.add(playerName);

        try {
            int boardId = boardRepo.create(playerId, 12, 15);

            Board board = boardRepo.getByPlayerId(playerId);
            assertNotNull(board);
            assertEquals(playerId, board.getPlayerId());
            assertEquals(12, board.getWidth());
            assertEquals(15, board.getHeight());

            int shipId = shipRepo.create(boardId, 3, 2, 4, "HORIZONTAL");

            var ships = shipRepo.getAllByBoardId(boardId);
            assertEquals(1, ships.size());
            assertEquals(shipId, ships.get(0).getId());
            assertEquals(3, ships.get(0).getSize());
            assertEquals(2, ships.get(0).getX());
            assertEquals(4, ships.get(0).getY());
            assertEquals("HORIZONTAL", ships.get(0).getOrientation());
            assertFalse(ships.get(0).isSunk());

            assertTrue(shipRepo.updateSunk(shipId, true));
            ships = shipRepo.getAllByBoardId(boardId);
            assertTrue(ships.get(0).isSunk());

            assertTrue(shipRepo.delete(shipId));
            assertEquals(0, shipRepo.getAllByBoardId(boardId).size());

            int obstacleId = obstacleRepo.create(boardId, "ROCK", 5, 6);

            var obstacles = obstacleRepo.getAllByBoardId(boardId);
            assertEquals(1, obstacles.size());
            assertEquals(obstacleId, obstacles.get(0).getId());
            assertEquals("ROCK", obstacles.get(0).getType());
            assertEquals(5, obstacles.get(0).getX());
            assertEquals(6, obstacles.get(0).getY());

            assertTrue(obstacleRepo.delete(obstacleId));
            assertEquals(0, obstacleRepo.getAllByBoardId(boardId).size());

            assertTrue(boardRepo.deleteByPlayerId(playerId));
            assertNull(boardRepo.getByPlayerId(playerId));

        } finally {
            playerRepo.delete(playerId);
        }
    }

    private String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null ? defaultValue : value;
    }
}
