package ru.university.task10.service;

import java.util.ArrayList;
import org.springframework.stereotype.Service;
import ru.university.task10.model.Player;
import ru.university.task10.repository.PlayerRepository;

@Service
public class PlayerService {
    private PlayerRepository repo;

    public PlayerService(PlayerRepository repo) {
        this.repo = repo;
    }

    public ArrayList<Player> getAll() {
        return repo.getAll();
    }

    public Player getById(int id) {
        return repo.getById(id);
    }

    public int add(String name) {
        if (!valid(name) || taken(name, 0)) return -1;
        return repo.add(name.trim());
    }

    public boolean rename(int id, String name) {
        if (repo.getById(id) == null || !valid(name) || taken(name, id)) return false;
        return repo.rename(id, name.trim());
    }

    public boolean delete(int id) {
        return repo.delete(id);
    }

    private boolean valid(String name) {
        return name != null && !name.trim().isEmpty() && name.trim().length() <= 80;
    }

    private boolean taken(String name, int id) {
        for (Player p : repo.getAll()) {
            if (p.getId() != id && p.getName().equalsIgnoreCase(name.trim())) return true;
        }
        return false;
    }
}
