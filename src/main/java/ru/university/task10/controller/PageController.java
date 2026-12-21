
package ru.university.task10.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String playersPage() {
        return "players";
    }

    @GetMapping("/game")
    public String gamePage() {
        return "game";
    }
}

