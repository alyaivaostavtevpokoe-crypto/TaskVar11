package ru.university.task10;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import ru.university.task10.model.Ship;
import ru.university.task10.model.Obstacle;
import ru.university.task10.repository.BoardRepository;
import ru.university.task10.repository.ShipRepository;
import ru.university.task10.repository.ObstacleRepository;
import ru.university.task10.service.PlayerService;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

public class RepositoryCrudTest {

    @Test
    public void shipsAndObstaclesSupportCrudAndBoardIsolation() {
        String url = System.getenv("TEST_DB_URL");
        assumeTrue(url != null && !url.isBlank());

        try (ConfigurableApplicationContext context = start(url)) {
            PlayerService players = context.getBean(PlayerService.class);
            BoardRepository boards = context.getBean(BoardRepository.class);
            ShipRepository ships = context.getBean(ShipRepository.class);
            ObstacleRepository obstacles = context.getBean(ObstacleRepository.class);

            int playerId = players.add("crud_" + System.nanoTime());
            int secondPlayerId = players.add("crud_second_" + System.nanoTime());

            assertTrue(playerId > 0);
            assertTrue(secondPlayerId > 0);

            int boardId = boards.create(playerId, 10, 10);
            int secondBoardId = boards.create(secondPlayerId, 10, 10);

            try {
                int shipId = ships.create(boardId, 3, 1, 2, "HORIZONTAL");
                assertTrue(shipId > 0);

                assertEquals(1, ships.getAllByBoardId(boardId).size());

                Ship ship = ships.getAllByBoardId(boardId).get(0);
                assertEquals(shipId, ship.getId());
                assertEquals(boardId, ship.getBoardId());
                assertEquals(3, ship.getSize());
                assertEquals(1, ship.getX());
                assertEquals(2, ship.getY());
                assertEquals("HORIZONTAL", ship.getOrientation());
                assertFalse(ship.isSunk());

                assertTrue(ships.updateSunk(shipId, true));
                assertTrue(ships.getAllByBoardId(boardId).get(0).isSunk());

                assertFalse(ships.getAllByBoardId(secondBoardId).stream()
                        .anyMatch(item -> item.getId() == shipId));

                assertTrue(ships.delete(shipId));
                assertFalse(ships.delete(shipId));
                assertTrue(ships.getAllByBoardId(boardId).isEmpty());

                int obstacleId = obstacles.create(boardId, "ROCK", 4, 5);
                assertTrue(obstacleId > 0);

                assertEquals(1, obstacles.getAllByBoardId(boardId).size());

                Obstacle obstacle = obstacles.getAllByBoardId(boardId).get(0);
                assertEquals(obstacleId, obstacle.getId());
                assertEquals(boardId, obstacle.getBoardId());
                assertEquals("ROCK", obstacle.getType());
                assertEquals(4, obstacle.getX());
                assertEquals(5, obstacle.getY());

                assertTrue(obstacles.getAllByBoardId(secondBoardId).isEmpty());

                assertTrue(obstacles.delete(obstacleId));
                assertFalse(obstacles.delete(obstacleId));
                assertTrue(obstacles.getAllByBoardId(boardId).isEmpty());

                int cascadeShipId = ships.create(boardId, 2, 0, 0, "VERTICAL");
                int cascadeObstacleId = obstacles.create(boardId, "TREE", 7, 7);

                assertTrue(cascadeShipId > 0);
                assertTrue(cascadeObstacleId > 0);

                assertTrue(players.delete(playerId));

                assertTrue(ships.getAllByBoardId(boardId).isEmpty());
                assertTrue(obstacles.getAllByBoardId(boardId).isEmpty());
            } finally {
                players.delete(playerId);
                players.delete(secondPlayerId);
            }
        }
    }

    private ConfigurableApplicationContext start(String url) {
        return new SpringApplicationBuilder(Main.class).run(
                "--app.console.enabled=false",
                "--spring.datasource.url=" + url,
                "--spring.datasource.username="
                        + System.getenv().getOrDefault("TEST_DB_USER", "postgres"),
                "--spring.datasource.password="
                        + System.getenv().getOrDefault("TEST_DB_PASSWORD", "")
        );
    }
}
