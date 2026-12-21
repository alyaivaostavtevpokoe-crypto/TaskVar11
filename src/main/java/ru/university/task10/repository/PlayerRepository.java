package ru.university.task10.repository;

import java.util.ArrayList;
import ru.university.task10.model.Player;

public interface PlayerRepository {
    ArrayList<Player> getAll();
    Player getById(int id);
    int add(String name);
    boolean rename(int id, String name);
    boolean delete(int id);
}
