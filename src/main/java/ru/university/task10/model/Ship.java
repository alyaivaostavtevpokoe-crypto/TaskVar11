package ru.university.task10.model;

public class Ship {
    private final int id;
    private final int boardId;
    private final int size;
    private final int x;
    private final int y;
    private final String orientation;
    private final boolean sunk;

    public Ship(int id, int boardId, int size, int x, int y,
                String orientation, boolean sunk) {
        this.id = id;
        this.boardId = boardId;
        this.size = size;
        this.x = x;
        this.y = y;
        this.orientation = orientation;
        this.sunk = sunk;
    }

    public int getId() {
        return id;
    }

    public int getBoardId() {
        return boardId;
    }

    public int getSize() {
        return size;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public String getOrientation() {
        return orientation;
    }

    public boolean isSunk() {
        return sunk;
    }
}
