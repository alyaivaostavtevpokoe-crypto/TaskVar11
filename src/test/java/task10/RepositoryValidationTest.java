package ru.university.task10;

import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import ru.university.task10.repository.BoardRepositoryDatabaseImpl;
import ru.university.task10.repository.ShipRepositoryDatabaseImpl;
import ru.university.task10.repository.ObstacleRepositoryDatabaseImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.*;

public class RepositoryValidationTest {

    @Test
    public void invalidShipParametersAreRejected() throws Exception {
        String url = System.getenv("TEST_DB_URL");
        assumeTrue(url != null && !url.isEmpty());

        PGSimpleDataSource ds = new PGSimpleDataSource();
        ds.setUrl(url);
        ds.setUser(env("TEST_DB_USER", "postgres"));
        ds.setPassword(env("TEST_DB_PASSWORD", ""));

        ShipRepositoryDatabaseImpl shipRepo = new ShipRepositoryDatabaseImpl(ds);

        assertThrows(IllegalArgumentException.class,
                () -> shipRepo.create(1, 0, 0, 0, "HORIZONTAL"));

        assertThrows(IllegalArgumentException.class,
                () -> shipRepo.create(1, 3, -1, 0, "HORIZONTAL"));

        assertThrows(IllegalArgumentException.class,
                () -> shipRepo.create(1, 3, 0, -1, "HORIZONTAL"));

        assertThrows(IllegalArgumentException.class,
                () -> shipRepo.create(1, 3, 0, 0, "DIAGONAL"));
    }

    @Test
    public void invalidObstacleParametersAreRejected() throws Exception {
        String url = System.getenv("TEST_DB_URL");
        assumeTrue(url != null && !url.isEmpty());

        PGSimpleDataSource ds = new PGSimpleDataSource();
        ds.setUrl(url);
        ds.setUser(env("TEST_DB_USER", "postgres"));
        ds.setPassword(env("TEST_DB_PASSWORD", ""));

        ObstacleRepositoryDatabaseImpl obstacleRepo =
                new ObstacleRepositoryDatabaseImpl(ds);

        assertThrows(IllegalArgumentException.class,
                () -> obstacleRepo.create(1, "", 0, 0));

        assertThrows(IllegalArgumentException.class,
                () -> obstacleRepo.create(1, "ROCK", -1, 0));

        assertThrows(IllegalArgumentException.class,
                () -> obstacleRepo.create(1, "ROCK", 0, -1));

        assertThrows(IllegalArgumentException.class,
                () -> obstacleRepo.create(1, null, 0, 0));
    }

    @Test
    public void invalidBoardDimensionsAreRejected() throws Exception {
        String url = System.getenv("TEST_DB_URL");
        assumeTrue(url != null && !url.isEmpty());

        PGSimpleDataSource ds = new PGSimpleDataSource();
        ds.setUrl(url);
        ds.setUser(env("TEST_DB_USER", "postgres"));
        ds.setPassword(env("TEST_DB_PASSWORD", ""));

        BoardRepositoryDatabaseImpl boardRepo =
                new BoardRepositoryDatabaseImpl(ds);

        assertThrows(IllegalArgumentException.class,
                () -> boardRepo.create(1, 0, 10));

        assertThrows(IllegalArgumentException.class,
                () -> boardRepo.create(1, 10, 0));

        assertThrows(IllegalArgumentException.class,
                () -> boardRepo.create(1, -1, 10));

        assertThrows(IllegalArgumentException.class,
                () -> boardRepo.create(1, 10, -1));
    }

    private String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null ? defaultValue : value;
    }
}
