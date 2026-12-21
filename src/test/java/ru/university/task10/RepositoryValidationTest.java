package ru.university.task10;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import ru.university.task10.repository.BoardRepository;
import ru.university.task10.repository.ShipRepository;
import ru.university.task10.repository.ObstacleRepository;
import ru.university.task10.service.PlayerService;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

public class RepositoryValidationTest {

    @Test
    public void repositoriesRejectInvalidData() {
        String url = System.getenv("TEST_DB_URL");
        assumeTrue(url != null && !url.isBlank());

        try (ConfigurableApplicationContext context = start(url)) {
            PlayerService players = context.getBean(PlayerService.class);
            BoardRepository boards = context.getBean(BoardRepository.class);
            ShipRepository ships = context.getBean(ShipRepository.class);
            ObstacleRepository obstacles = context.getBean(ObstacleRepository.class);

            int playerId = players.add("validation_" + System.nanoTime());
            assertTrue(playerId > 0);

            try {
                int boardId = boards.create(playerId, 10, 10);

                assertThrows(IllegalArgumentException.class,
                        () -> boards.create(playerId, 0, 10));
                assertThrows(IllegalArgumentException.class,
                        () -> boards.create(playerId, 10, -1));

                assertThrows(IllegalArgumentException.class,
                        () -> ships.create(boardId, 0, 1, 1, "HORIZONTAL"));
                assertThrows(IllegalArgumentException.class,
                        () -> ships.create(boardId, -2, 1, 1, "HORIZONTAL"));
                assertThrows(IllegalArgumentException.class,
                        () -> ships.create(boardId, 2, -1, 1, "HORIZONTAL"));
                assertThrows(IllegalArgumentException.class,
                        () -> ships.create(boardId, 2, 1, -1, "HORIZONTAL"));
                assertThrows(IllegalArgumentException.class,
                        () -> ships.create(boardId, 2, 1, 1, "DIAGONAL"));
                assertThrows(IllegalArgumentException.class,
                        () -> ships.create(boardId, 2, 1, 1, null));

                assertThrows(IllegalArgumentException.class,
                        () -> obstacles.create(boardId, null, 1, 1));
                assertThrows(IllegalArgumentException.class,
                        () -> obstacles.create(boardId, "", 1, 1));
                assertThrows(IllegalArgumentException.class,
                        () -> obstacles.create(boardId, "ROCK", -1, 1));
                assertThrows(IllegalArgumentException.class,
                        () -> obstacles.create(boardId, "ROCK", 1, -1));
            } finally {
                players.delete(playerId);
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
