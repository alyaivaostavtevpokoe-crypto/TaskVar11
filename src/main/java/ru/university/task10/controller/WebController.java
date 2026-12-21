package ru.university.task10.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ru.university.task10.model.Board;
import ru.university.task10.model.Player;
import ru.university.task10.model.Unit;
import ru.university.task10.model.Wall;
import ru.university.task10.repository.BoardRepository;
import ru.university.task10.service.BattleService;
import ru.university.task10.service.PlayerService;

import java.util.ArrayList;
import java.util.List;

@Controller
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

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        model.addAttribute("players", players.getAll());
        model.addAttribute("activePlayerId",
                session.getAttribute(ACTIVE_PLAYER));
        return "players";
    }

    @PostMapping("/players")
    public String addPlayer(@RequestParam String name,
                            RedirectAttributes redirect) {
        int id = players.add(name);

        if (id == -1) {
            redirect.addFlashAttribute("error",
                    "Не удалось создать игрока. Проверьте имя.");
        } else {
            redirect.addFlashAttribute("message",
                    "Игрок успешно создан.");
        }

        return "redirect:/";
    }

    @PostMapping("/players/{id}/select")
    public String selectPlayer(@PathVariable int id,
                               HttpSession session,
                               RedirectAttributes redirect) {
        Player player = players.getById(id);

        if (player == null) {
            redirect.addFlashAttribute("error", "Игрок не найден.");
            return "redirect:/";
        }

        Board board = boards.getByPlayerId(id);

        if (board == null) {
            int boardId = boards.create(id, 10, 10);
            battle.setBoardId(boardId);
        } else {
            battle.setBoardId(board.getId());
        }

        session.setAttribute(ACTIVE_PLAYER, id);

        return "redirect:/game";
    }

    @PostMapping("/players/{id}/rename")
    public String renamePlayer(@PathVariable int id,
                               @RequestParam String name,
                               RedirectAttributes redirect) {
        if (players.rename(id, name)) {
            redirect.addFlashAttribute("message",
                    "Имя игрока изменено.");
        } else {
            redirect.addFlashAttribute("error",
                    "Не удалось изменить имя. Проверьте данные.");
        }

        return "redirect:/";
    }

    @PostMapping("/players/{id}/delete")
    public String deletePlayer(@PathVariable int id,
                               HttpSession session,
                               RedirectAttributes redirect) {
        Object active = session.getAttribute(ACTIVE_PLAYER);

        if (active instanceof Integer && (Integer) active == id) {
            redirect.addFlashAttribute("error",
                    "Сначала выберите другого игрока.");
            return "redirect:/";
        }

        if (players.delete(id)) {
            redirect.addFlashAttribute("message",
                    "Игрок удалён.");
        } else {
            redirect.addFlashAttribute("error",
                    "Игрок не найден.");
        }

        return "redirect:/";
    }

    @GetMapping("/game")
    public String game(Model model, HttpSession session,
                       RedirectAttributes redirect) {
        Integer playerId = (Integer) session.getAttribute(ACTIVE_PLAYER);

        if (playerId == null) {
            redirect.addFlashAttribute("error",
                    "Сначала выберите игрока.");
            return "redirect:/";
        }

        Player player = players.getById(playerId);

        if (player == null) {
            session.removeAttribute(ACTIVE_PLAYER);
            redirect.addFlashAttribute("error",
                    "Игрок больше не существует.");
            return "redirect:/";
        }

        Board board = boards.getByPlayerId(playerId);

        if (board == null) {
            int boardId = boards.create(playerId, 10, 10);
            battle.setBoardId(boardId);
        } else {
            battle.setBoardId(board.getId());
        }

        model.addAttribute("player", player);
        model.addAttribute("units", battle.getUnits());
        model.addAttribute("walls", battle.getWalls());
        model.addAttribute("boardRows", createBoard());

        return "game";
    }

    @PostMapping("/game/units")
    public String addUnit(@RequestParam String name,
                          @RequestParam int x,
                          @RequestParam int y,
                          @RequestParam int form,
                          @RequestParam int hp,
                          @RequestParam int speed,
                          @RequestParam int range,
                          @RequestParam int damage,
                          RedirectAttributes redirect) {
        int id = battle.addUnit(name, x, y, form, hp,
                speed, range, damage);

        redirect.addFlashAttribute(id == -1 ? "error" : "message",
                id == -1 ? "Не удалось добавить юнит."
                        : "Юнит U" + id + " добавлен.");

        return "redirect:/game";
    }

    @PostMapping("/game/walls")
    public String addWall(@RequestParam String name,
                          @RequestParam int x,
                          @RequestParam int y,
                          @RequestParam int form,
                          RedirectAttributes redirect) {
        int id = battle.addWall(name, x, y, form);

        redirect.addFlashAttribute(id == -1 ? "error" : "message",
                id == -1 ? "Не удалось добавить препятствие."
                        : "Препятствие B" + id + " добавлено.");

        return "redirect:/game";
    }

    @PostMapping("/game/units/{id}/delete")
    public String removeUnit(@PathVariable int id,
                             RedirectAttributes redirect) {
        boolean removed = battle.removeUnit(id);

        redirect.addFlashAttribute(removed ? "message" : "error",
                removed ? "Юнит удалён." : "Юнит не найден.");

        return "redirect:/game";
    }

    @PostMapping("/game/walls/{id}/delete")
    public String removeWall(@PathVariable int id,
                             RedirectAttributes redirect) {
        boolean removed = battle.removeWall(id);

        redirect.addFlashAttribute(removed ? "message" : "error",
                removed ? "Препятствие удалено."
                        : "Препятствие не найдено.");

        return "redirect:/game";
    }

    @PostMapping("/game/move")
    public String move(@RequestParam int id,
                       @RequestParam int direction,
                       @RequestParam int steps,
                       RedirectAttributes redirect) {
        boolean moved = battle.move(id, direction, steps);

        redirect.addFlashAttribute(moved ? "message" : "error",
                moved ? "Юнит перемещён."
                        : "Не удалось переместить юнит.");

        return "redirect:/game";
    }

    @PostMapping("/game/shoot")
    public String shoot(@RequestParam int id,
                        @RequestParam int direction,
                        RedirectAttributes redirect) {
        redirect.addFlashAttribute("message",
                battle.shoot(id, direction));

        return "redirect:/game";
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

    public static class CellView {
        private final int x;
        private final int y;
        private final String value;
        private final String cssClass;

        public CellView(int x, int y, String value, String cssClass) {
            this.x = x;
            this.y = y;
            this.value = value;
            this.cssClass = cssClass;
        }

        public int getX() { return x; }
        public int getY() { return y; }
        public String getValue() { return value; }
        public String getCssClass() { return cssClass; }
    }
}

