package com.jschxll.tetris;

import java.util.List;

public class Tile {
    private List<Point> tilePosition;
    private String color;
    private BlockType blockType;

    public Tile(List<Point> tilePosition, BlockType type) {
        this.tilePosition = tilePosition;
        this.blockType = type;
    }

    public Tile() {

    }

    public BlockType getBlockType() {
        return blockType;
    }

    public List<Point> getTilePosition() {
        return tilePosition;
    }

    public void setColor(String color) {
        this.color = color;
        for (Point p : tilePosition) {
            p.setColor(color);
        }
    }

    public String getColor() {
        return this.color;
    }

    @Override
    public String toString() {
        return "Tile{" +
                "tilePosition=" + tilePosition +
                '}';
    }
}
