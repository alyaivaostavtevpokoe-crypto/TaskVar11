package ru.university.task10.model;

public class Obstacle {
    private final int id;
    private final int boardId;
    private final String type;
    private final int x;
    private final int y;

    public Obstacle(int id, int boardId, String type, int x, int y) {
        this.id = id;
        this.boardId = boardId;
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public int getId() {
        return id;
    }

    public int getBoardId() {
        return boardId;
    }

    public String getType() {
        return type;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
