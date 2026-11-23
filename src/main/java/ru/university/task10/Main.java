package ru.university.task10;

import java.sql.SQLException;
import java.util.Scanner;
import org.postgresql.ds.PGSimpleDataSource;
import ru.university.task10.controller.CmdController;
import ru.university.task10.model.Board;
import ru.university.task10.model.Player;
import ru.university.task10.repository.BattleRepository;
import ru.university.task10.repository.BattleRepositoryDatabaseImpl;
import ru.university.task10.repository.BoardRepositoryDatabaseImpl;
import ru.university.task10.repository.PlayerRepositoryDatabaseImpl;
import ru.university.task10.repository.ShipRepositoryDatabaseImpl;
import ru.university.task10.repository.ObstacleRepositoryDatabaseImpl;
import ru.university.task10.service.BattleService;
import ru.university.task10.service.PlayerService;

public class Main {
    public static void main(String[] args) {
        PGSimpleDataSource ds = new PGSimpleDataSource();
        ds.setUrl(env("DB_URL", "jdbc:postgresql://localhost:5432/taskvar10"));
        ds.setUser(env("DB_USER", "postgres"));
        ds.setPassword(env("DB_PASSWORD", ""));

        PlayerRepositoryDatabaseImpl playerRepo =
                new PlayerRepositoryDatabaseImpl(ds);

        try {
            playerRepo.init();
        } catch (SQLException e) {
            System.out.println("Не удалось подключиться к базе игроков: " + e.getMessage());
            return;
        }

        ShipRepositoryDatabaseImpl shipRepo =
                new ShipRepositoryDatabaseImpl(ds);
        ObstacleRepositoryDatabaseImpl obstacleRepo =
                new ObstacleRepositoryDatabaseImpl(ds);

        try {
            shipRepo.init();
            obstacleRepo.init();
        } catch (SQLException e) {
            System.out.println("Не удалось создать таблицы кораблей и препятствий: "
                    + e.getMessage());
            return;
        }

        PlayerService players = new PlayerService(playerRepo);
        BoardRepositoryDatabaseImpl boardRepo =
                new BoardRepositoryDatabaseImpl(ds);

        Scanner scanner = new Scanner(System.in);

        try {
            Player player = selectPlayer(players, scanner);

            if (player == null) {
                System.out.println("Игрок не выбран.");
                return;
            }

            Board board = boardRepo.getByPlayerId(player.getId());

            if (board == null) {
                int boardId = boardRepo.create(player.getId(), 10, 10);
                board = new Board(boardId, player.getId(), 10, 10);
                System.out.println("Создана новая игровая доска.");
            } else {
                System.out.println("Загружена игровая доска игрока "
                        + player.getName() + ".");
            }

            BattleRepository repo =
                    new BattleRepositoryDatabaseImpl(ds, board.getId());

            BattleService service = new BattleService(repo);

            CmdController controller =
                    new CmdController(service, players, scanner);

            controller.run();

        } catch (SQLException e) {
            System.out.println("Ошибка работы с базой данных: " + e.getMessage());
        }
    }

    private static Player selectPlayer(PlayerService players, Scanner scanner)
            throws SQLException {

        while (true) {
            System.out.println("\n=== Выбор игрока ===");

            for (Player p : players.getAll()) {
                System.out.println(p.getId() + ". " + p.getName());
            }

            System.out.println("0. Создать игрока");
            System.out.println("-1. Выход");
            System.out.print("Выбор: ");

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Введите число.");
                continue;
            }

            if (choice == -1) {
                return null;
            }

            if (choice == 0) {
                System.out.print("Имя нового игрока: ");
                String name = scanner.nextLine();

                int id = players.add(name);

                if (id == -1) {
                    System.out.println("Не удалось создать игрока.");
                } else {
                    System.out.println("Игрок создан.");
                    return players.getById(id);
                }

                continue;
            }

            Player player = players.getById(choice);

            if (player != null) {
                return player;
            }

            System.out.println("Игрок с таким ID не найден.");
        }
    }

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isEmpty() ? defaultValue : value;
    }
}
