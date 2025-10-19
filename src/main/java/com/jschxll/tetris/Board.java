package com.jschxll.tetris;

import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

import java.util.*;

public class Board extends Pane {
    public static final int TILE_SIZE = 40;
    private final int[][] boardLayout = {
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0}};

    public final int BOARD_Y = boardLayout.length;
    public final int BOARD_X = boardLayout[0].length;

    private Tile currentTile = null;
    private Tile nextTile;

    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private final int DOWN_DIRECTION = 0;
    private final int RIGHT_DIRECTION = 1;
    private final int LEFT_DIRECTION = 2;

    private boolean isGameOver = false;
    private final List<Point> points = new ArrayList<>();

    private final NextTilePane nextTilePane;

    public Board(NextTilePane nextTilePane) {
        this.nextTilePane = nextTilePane;

        init();
        setupControls();
    }

    private void init() {
        for (int i = 0; i < boardLayout.length; i++) {
            for (int j = 0; j < boardLayout[i].length; j++) {
                Pane tilePane = new Pane();
                tilePane.setPrefSize(TILE_SIZE, TILE_SIZE);
                tilePane.setStyle("-fx-background-color: black;"
                        + "-fx-border-color: white");
                tilePane.setLayoutX(j * TILE_SIZE);
                tilePane.setLayoutY(i * TILE_SIZE);
                this.getChildren().add(tilePane);
            }
        }
    }

    public void updateBoard() {
        for (int i = 0; i < boardLayout.length; i++) {
            for (int j = 0; j < boardLayout[i].length; j++) {
                int finalJ = j;
                int finalI = i;

                Pane pane = (Pane) this.getChildren().stream()
                        .filter(child -> child.getLayoutX() / TILE_SIZE == finalJ
                                && (child.getLayoutY() / TILE_SIZE) == finalI)
                        .findFirst()
                        .orElse(null);

                if (pane != null) {
                    if (boardLayout[i][j] == 1) {
                        int finalJ1 = j;
                        int finalI1 = i;

                        Point matching = points.stream()
                                .filter(p -> p.getX() == finalJ1 && p.getY() == finalI1)
                                .findFirst()
                                .orElse(null);

                        String color = (matching != null && matching.getColor() != null) ? matching.getColor() : "red";
                        pane.setStyle("-fx-background-color: " + color + ";"
                                + "-fx-border-color: black");
                    } else {
                        pane.setStyle("-fx-background-color: black;"
                                + "-fx-border-color: white");
                    }
                }
            }
        }
    }

    public void addBlock() {
        BlockType[] types = {BlockType.I, BlockType.J, BlockType.L, BlockType.O, BlockType.Z, BlockType.S, BlockType.T};
        int thisBlockIndex = (int) (Math.random() * types.length);
        int nextBlockIndex = (int) (Math.random() * types.length);

        BlockGenerator generator = new BlockGenerator();

        if (nextTile != null) {
            currentTile = nextTile;
        } else {
            currentTile = generator.generate(types[thisBlockIndex], this);
        }

        nextTile = generator.generate(types[nextBlockIndex], this);
        nextTilePane.update(nextTile, this);

        points.addAll(currentTile.getTilePosition());

        for (Point point : currentTile.getTilePosition()) {
            boardLayout[point.getY()][point.getX()] = 1;
        }
    }

    private void setupControls() {
        this.setOnKeyPressed(e -> pressedKeys.add(e.getCode()));
        this.setOnKeyReleased(e -> pressedKeys.remove(e.getCode()));
    }

    public void handleControls() {
        this.requestFocus();
        if (pressedKeys.contains(KeyCode.DOWN)) {
            letTileFall(DOWN_DIRECTION);
        } else if (pressedKeys.contains(KeyCode.RIGHT)) {
            letTileFall(RIGHT_DIRECTION);
        } else if (pressedKeys.contains(KeyCode.LEFT)) {
            letTileFall(LEFT_DIRECTION);
        } else if (pressedKeys.contains(KeyCode.UP)) {
            BlockGenerator.rotateTile(currentTile, this);
            letTileFall(DOWN_DIRECTION);
        } else {
            letTileFall(DOWN_DIRECTION);
        }
    }

    public boolean noCollidingTile(Tile tile, int direction) {
        for (Point point : tile.getTilePosition()) {
            int newY = point.getY();
            int newX = point.getX();

            switch (direction) {
                case DOWN_DIRECTION -> newY += 1;
                case RIGHT_DIRECTION -> newX += 1;
                case LEFT_DIRECTION -> newX -= 1;
            }

            if (direction == LEFT_DIRECTION && newX < 0) {
                return false;
            }
            if (direction == RIGHT_DIRECTION && newX >= BOARD_X) {
                return false;
            }

            if (direction == DOWN_DIRECTION && newY >= BOARD_Y) {
                return false;
            }

            if (boardLayout[newY][newX] == 1 && !tile.getTilePosition().contains(new Point(newX, newY))) {
                return false;
            }
        }
        return true;
    }

    public boolean rowFilled(int y) {
        for (int i = 0; i < BOARD_X; i++) {
            if (boardLayout[y][i] == 0) {
                return false;
            }
        }
        return true;
    }

    public void deleteRow(int y) {
        for (int i = 0; i < BOARD_X; i++) {
            boardLayout[y][i] = 0;
        }
    }

    public void moveRowsDown(int y) {
        for (int i = y; i > 0; i--) {
            boardLayout[i] = Arrays.copyOf(boardLayout[i - 1], BOARD_X);
        }

        points.removeIf(p -> p.getY() == y);
        for (Point p : points) {
            if (p.getY() < y) {
                p.setY(p.getY() + 1);
            }
        }
    }

    public void letTileFall(int direction) {
        boolean canMove = noCollidingTile(this.currentTile, direction);

        if (!canMove && (direction == LEFT_DIRECTION || direction == RIGHT_DIRECTION)) {
            direction = DOWN_DIRECTION;
            canMove = noCollidingTile(this.currentTile, DOWN_DIRECTION);
        }

        int maxYValue = Objects.requireNonNull(currentTile.getTilePosition().stream().max(Comparator.comparingInt(Point::getY)).orElse(null)).getY();
        if (!canMove && maxYValue <= 1) {
            isGameOver = true;
        }

        if (canMove) {
            // clear old positions
            for (Point p : this.currentTile.getTilePosition()) {
                boardLayout[p.getY()][p.getX()] = 0;
            }

            for (Point p : this.currentTile.getTilePosition()) {
                switch (direction) {
                    case DOWN_DIRECTION -> p.setY(p.getY() + 1);
                    case RIGHT_DIRECTION -> p.setX(p.getX() + 1);
                    case LEFT_DIRECTION -> p.setX(p.getX() - 1);
                }
            }

            for (Point p : this.currentTile.getTilePosition()) {
                boardLayout[p.getY()][p.getX()] = 1;
            }

            updateBoard();
        } else {
            // Delete row when it's full
            List<Integer> fullRows = new ArrayList<>();
            for (Point p : this.currentTile.getTilePosition()) {
                if (rowFilled(p.getY()) && !fullRows.contains(p.getY())) {
                    fullRows.add(p.getY());
                }
            }
            for (int row : fullRows) {
                deleteRow(row);
                moveRowsDown(row);
            }
            addBlock();
        }
    }

    public void play() {
        handleControls();
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public int[][] getBoardLayout() {
        return boardLayout;
    }
}
