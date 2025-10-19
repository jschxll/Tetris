package com.jschxll.tetris;

import java.util.Comparator;
import java.util.List;

public class BlockGenerator {

    public Tile generate(BlockType type, Board board, int... spawn) {
        int boardX = board.BOARD_X;
        int blockWidth = getBlockWidth(type);

        int startX;
        if (spawn.length > 0) {
            startX = spawn[0];
        } else {
            startX = (int) (Math.random() * (boardX - blockWidth));
        }

        switch (type) {
            case I -> {
                Tile i = new Tile(List.of(
                        new Point(startX, 0),
                        new Point(startX, 1),
                        new Point(startX, 2),
                        new Point(startX, 3)
                ), BlockType.I);
                i.setColor("cyan");
                return i;
            }
            case J -> {
                Tile j = new Tile(List.of(
                        new Point(startX + 1, 0),
                        new Point(startX + 1, 1),
                        new Point(startX + 1, 2),
                        new Point(startX, 2)
                ), BlockType.J);
                j.setColor("blue");
                return j;
            }
            case L -> {
                Tile l = new Tile(List.of(
                        new Point(startX, 0),
                        new Point(startX, 1),
                        new Point(startX, 2),
                        new Point(startX + 1, 2)
                ), BlockType.L);
                l.setColor("orange");
                return l;
            }
            case O -> {
                Tile o = new Tile(List.of(
                        new Point(startX, 0),
                        new Point(startX + 1, 0),
                        new Point(startX, 1),
                        new Point(startX + 1, 1)
                ), BlockType.O);
                o.setColor("yellow");
                return o;
            }
            case S -> {
                Tile s = new Tile(List.of(
                        new Point(startX + 2, 0),
                        new Point(startX + 1, 0),
                        new Point(startX + 1, 1),
                        new Point(startX, 1)
                ), BlockType.S);
                s.setColor("green");
                return s;
            }
            case T -> {
                Tile t = new Tile(List.of(
                        new Point(startX, 0),
                        new Point(startX + 1, 0),
                        new Point(startX + 2, 0),
                        new Point(startX + 1, 1)
                ), BlockType.T);
                t.setColor("purple");
                return t;
            }
            case Z -> {
                Tile z = new Tile(List.of(
                        new Point(startX, 0),
                        new Point(startX + 1, 0),
                        new Point(startX + 1, 1),
                        new Point(startX + 2, 1)
                ), BlockType.Z);
                z.setColor("red");
                return z;
            }
        }
        return null;
    }

    public static void rotateTile(Tile tile, Board board) {
        List<Point> tilePoints = tile.getTilePosition();
        if (tile.getBlockType() == BlockType.O) {
            return;
        }

        // Remove old points
        for (Point p : tilePoints) {
            board.getBoardLayout()[p.getY()][p.getX()] = 0;
        }

        Point pivot = tilePoints.get(1);

        for (Point p : tilePoints) {
            int x = p.getX();
            int y = p.getY();

            int newX = pivot.getX() + (y - pivot.getY());
            int newY = pivot.getY() - (x - pivot.getX());
            p.setX(newX);
            p.setY(newY);
        }


        // If the point with the min / max x-value is out of bounds,
        // all points are moved by the points difference to the min / max bounds of the board
        Point minXPoint = tilePoints.stream().min(Comparator.comparingInt(Point::getX)).orElse(null);
        Point maxXPoint = tilePoints.stream().max(Comparator.comparingInt(Point::getX)).orElse(null);

        if (minXPoint == null || maxXPoint == null) return;

        int difference;
        if (minXPoint.getX() < 0) {
            difference = Math.abs(minXPoint.getX());

            for (Point p : tilePoints) {
                p.setX(p.getX() + difference);
            }
        } else if (maxXPoint.getX() >= board.BOARD_X) {
            difference = maxXPoint.getX() - (board.BOARD_X - 1);

            for (Point p : tilePoints) {
                p.setX(p.getX() - difference);
            }
        }
    }

    public static int getBlockWidth(BlockType type) {
        return switch (type) {
            case I -> 1;
            case J, L, O -> 2;
            case S, Z, T -> 3;
        };
    }
}
