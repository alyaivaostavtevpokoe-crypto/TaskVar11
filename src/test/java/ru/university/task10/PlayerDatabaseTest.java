package ru.university.task10;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import ru.university.task10.repository.PlayerRepository;
import ru.university.task10.service.PlayerService;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

public class PlayerDatabaseTest {
    @Test
    public void playerIsSavedInPostgres() {
        String url = System.getenv("TEST_DB_URL");
        assumeTrue(url != null && !url.isBlank());
        String name = "игрок_" + System.nanoTime();

        try (ConfigurableApplicationContext first = start(url)) {
            PlayerService players = first.getBean(PlayerService.class);
            int id = players.add(name);
            assertTrue(id > 0);
            try (ConfigurableApplicationContext second = start(url)) {
                PlayerService other = second.getBean(PlayerService.class);
                assertEquals(name, other.getById(id).getName());
                assertTrue(players.rename(id, name + "_2"));
                assertEquals(name + "_2", other.getById(id).getName());
                assertEquals(-1, other.add(name.toUpperCase() + "_2"));

                PlayerRepository repo = second.getBean(PlayerRepository.class);
                assertEquals(-1, repo.add(name + "_2"));
            } finally {
                assertTrue(players.delete(id));
            }
            assertNull(players.getById(id));
        }
    }

    private ConfigurableApplicationContext start(String url) {
        return new SpringApplicationBuilder(Main.class).run(
                "--app.console.enabled=false",
                "--spring.main.web-application-type=none",
                "--spring.datasource.url=" + url,
                "--spring.datasource.username=" + System.getenv().getOrDefault("TEST_DB_USER", "postgres"),
                "--spring.datasource.password=" + System.getenv().getOrDefault("TEST_DB_PASSWORD", "")
        );
    }
}
