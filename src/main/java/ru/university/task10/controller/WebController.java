
package ru.university.task10.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ru.university.task10.model.Board;
import ru.university.task10.model.Player;
import ru.university.task10.model.Unit;
import ru.university.task10.model.Wall;
import ru.university.task10.repository.BoardRepository;
import ru.university.task10.service.BattleService;
import ru.university.task10.service.PlayerService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class WebController {

    private static final String ACTIVE_PLAYER = "activePlayerId";

    private final PlayerService players;
    private final BattleService battle;
    private final BoardRepository boards;

    public WebController(PlayerService players,
                         BattleService battle,
                         BoardRepository boards) {
        this.players = players;
        this.battle = battle;
        this.boards = boards;
    }

    // ---------- ИГРОКИ ----------

    @GetMapping("/players")
    public List<Player> getPlayers() {
        return players.getAll();
    }

    @PostMapping("/players")
    public ResponseEntity<?> addPlayer(@RequestBody PlayerRequest request) {
        int id = players.add(request.name());

        if (id == -1) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Не удалось создать игрока. Проверьте имя."));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "id", id,
                        "message", "Игрок успешно создан."
                ));
    }

    @PostMapping("/players/{id}/select")
    public ResponseEntity<?> selectPlayer(@PathVariable int id,
                                          HttpSession session) {
        Player player = players.getById(id);

        if (player == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Игрок не найден."));
        }

        activateBoard(id);
        session.setAttribute(ACTIVE_PLAYER, id);

        return ResponseEntity.ok(Map.of(
                "message", "Игрок выбран.",
                "playerId", id
        ));
    }

    @PutMapping("/players/{id}")
    public ResponseEntity<?> renamePlayer(@PathVariable int id,
                                          @RequestBody PlayerRequest request) {
        if (players.rename(id, request.name())) {
            return ResponseEntity.ok(
                    Map.of("message", "Имя игрока изменено.")
            );
        }

        return ResponseEntity.badRequest()
                .body(Map.of("message",
                        "Не удалось изменить имя. Проверьте данные."));
    }

    @DeleteMapping("/players/{id}")
    public ResponseEntity<?> deletePlayer(@PathVariable int id,
                                          HttpSession session) {
        Object active = session.getAttribute(ACTIVE_PLAYER);

        if (active instanceof Integer && (Integer) active == id) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message",
                            "Сначала выберите другого игрока."));
        }

        if (players.delete(id)) {
            return ResponseEntity.ok(
                    Map.of("message", "Игрок удалён.")
            );
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Игрок не найден."));
    }

    // ---------- ИГРОВОЕ ПОЛЕ ----------

    @GetMapping("/game")
    public ResponseEntity<?> getGame(HttpSession session) {
        Player player = getActivePlayer(session);

        if (player == null) {
            return unauthorized();
        }

        activateBoard(player.getId());

        List<List<CellView>> cells = createBoard();

        GameState state = new GameState(
                player,
                battle.getWidth(),
                battle.getHeight(),
                battle.getUnits(),
                battle.getWalls(),
                cells
        );

        return ResponseEntity.ok(state);
    }

    @PostMapping("/game/units")
    public ResponseEntity<?> addUnit(@RequestBody UnitRequest request,
                                     HttpSession session) {
        if (!hasActivePlayer(session)) {
            return unauthorized();
        }

        activateBoard((Integer) session.getAttribute(ACTIVE_PLAYER));

        int id = battle.addUnit(
                request.name(), request.x(), request.y(), request.form(),
                request.hp(), request.speed(), request.range(), request.damage()
        );

        if (id == -1) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Не удалось добавить юнит."));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Юнит U" + id + " добавлен."));
    }

    @PostMapping("/game/walls")
    public ResponseEntity<?> addWall(@RequestBody WallRequest request,
                                     HttpSession session) {
        if (!hasActivePlayer(session)) {
            return unauthorized();
        }

        activateBoard((Integer) session.getAttribute(ACTIVE_PLAYER));

        int id = battle.addWall(
                request.name(), request.x(), request.y(), request.form()
        );

        if (id == -1) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Не удалось добавить препятствие."));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Препятствие B" + id + " добавлено."));
    }

    @DeleteMapping("/game/units/{id}")
    public ResponseEntity<?> removeUnit(@PathVariable int id,
                                        HttpSession session) {
        if (!hasActivePlayer(session)) {
            return unauthorized();
        }

        activateBoard((Integer) session.getAttribute(ACTIVE_PLAYER));

        if (battle.removeUnit(id)) {
            return ResponseEntity.ok(
                    Map.of("message", "Юнит удалён.")
            );
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Юнит не найден."));
    }

    @DeleteMapping("/game/walls/{id}")
    public ResponseEntity<?> removeWall(@PathVariable int id,
                                        HttpSession session) {
        if (!hasActivePlayer(session)) {
            return unauthorized();
        }

        activateBoard((Integer) session.getAttribute(ACTIVE_PLAYER));

        if (battle.removeWall(id)) {
            return ResponseEntity.ok(
                    Map.of("message", "Препятствие удалено.")
            );
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Препятствие не найдено."));
    }

    @PutMapping("/game/units/{id}/move")
    public ResponseEntity<?> move(@PathVariable int id,
                                  @RequestBody MoveRequest request,
                                  HttpSession session) {
        if (!hasActivePlayer(session)) {
            return unauthorized();
        }

        activateBoard((Integer) session.getAttribute(ACTIVE_PLAYER));

        if (battle.move(id, request.direction(), request.steps())) {
            return ResponseEntity.ok(
                    Map.of("message", "Юнит перемещён.")
            );
        }

        return ResponseEntity.badRequest()
                .body(Map.of("message",
                        "Не удалось переместить юнит."));
    }

    @PostMapping("/game/shoot")
    public ResponseEntity<?> shoot(@RequestBody ShootRequest request,
                                   HttpSession session) {
        if (!hasActivePlayer(session)) {
            return unauthorized();
        }

        activateBoard((Integer) session.getAttribute(ACTIVE_PLAYER));

        String result = battle.shoot(
                request.id(), request.direction()
        );

        return ResponseEntity.ok(Map.of("message", result));
    }

    @PostMapping("/game/exit")
    public ResponseEntity<?> exitGame(HttpSession session) {
        session.removeAttribute(ACTIVE_PLAYER);

        return ResponseEntity.ok(
                Map.of("message", "Вы вышли из игры.")
        );
    }

    // ---------- ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ----------

    private Player getActivePlayer(HttpSession session) {
        Object active = session.getAttribute(ACTIVE_PLAYER);

        if (!(active instanceof Integer)) {
            return null;
        }

        return players.getById((Integer) active);
    }

    private boolean hasActivePlayer(HttpSession session) {
        return getActivePlayer(session) != null;
    }

    private void activateBoard(int playerId) {
        Board board = boards.getByPlayerId(playerId);

        if (board == null) {
            int boardId = boards.create(playerId, 10, 10);
            battle.setBoardId(boardId);
        } else {
            battle.setBoardId(board.getId());
        }
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Сначала выберите игрока."));
    }

    private List<List<CellView>> createBoard() {
        List<List<CellView>> rows = new ArrayList<>();

        for (int y = 0; y < battle.getHeight(); y++) {
            List<CellView> row = new ArrayList<>();

            for (int x = 0; x < battle.getWidth(); x++) {
                String value = battle.cell(x, y);

                String cssClass = "empty";

                if (value.startsWith("U")) {
                    cssClass = "unit";
                } else if (value.startsWith("B")) {
                    cssClass = "wall";
                }

                row.add(new CellView(x, y, value, cssClass));
            }

            rows.add(row);
        }

        return rows;
    }

    // ---------- DTO ----------

    public record PlayerRequest(String name) {}

    public record UnitRequest(
            String name,
            int x,
            int y,
            int form,
            int hp,
            int speed,
            int range,
            int damage
    ) {}

    public record WallRequest(
            String name,
            int x,
            int y,
            int form
    ) {}

    public record MoveRequest(int direction, int steps) {}

    public record ShootRequest(int id, int direction) {}

    public record GameState(
            Player player,
            int width,
            int height,
            ArrayList<Unit> units,
            ArrayList<Wall> walls,
            List<List<CellView>> cells
    ) {}

    public record CellView(
            int x,
            int y,
            String value,
            String cssClass
    ) {}
}
