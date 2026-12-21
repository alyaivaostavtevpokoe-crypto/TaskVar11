package ru.university.task10.model;

public class Board {
    private final int id;
    private final int playerId;
    private final int width;
    private final int height;

    public Board(int id, int playerId, int width, int height) {
        this.id = id;
        this.playerId = playerId;
        this.width = width;
        this.height = height;
    }

    public int getId() {
        return id;
    }

    public int getPlayerId() {
        return playerId;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
