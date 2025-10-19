package com.jschxll.tetris;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.List;

public class NextTilePane extends BorderPane {
    int maxBlockSize = 4;
    private final Pane rootPane;

    public NextTilePane() {
        this.setStyle("-fx-background-color: black");

        Label label = new Label("NEXT BLOCK");
        label.setFont(Font.loadFont(getClass().getResourceAsStream("PressStart2P-Regular.ttf"), 20));
        label.setTextFill(Color.PURPLE);

        label.setAlignment(Pos.TOP_CENTER);
        setMargin(label, new Insets(20));
        this.setTop(label);

        this.rootPane = initBlockView();
        setMargin(rootPane, new Insets(0, 40, 0, 40));
    }

    public Pane initBlockView() {
        Pane rootPane = new Pane();
        for (int i = 0; i < maxBlockSize; i++) {
            for (int j = 0; j < maxBlockSize; j++) {
                Pane pane = new Pane();
                pane.setPrefSize(Board.TILE_SIZE, Board.TILE_SIZE);

                double panePosX = (j * Board.TILE_SIZE);
                double panePosY = (i * Board.TILE_SIZE);
                pane.setLayoutX(panePosX);
                pane.setLayoutY(panePosY);

                pane.setStyle("-fx-border-color: white");
                rootPane.getChildren().add(pane);
            }
        }
        this.setCenter(rootPane);
        return rootPane;
    }

    public void update(Tile tile, Board board) {
        for (Node node : rootPane.getChildren()) {
            node.setStyle("-fx-border-color: white");
        }

        List<Node> nodes = rootPane.getChildren().stream().filter(node -> node instanceof Pane).toList();
        List<Point> points = new BlockGenerator().generate(tile.getBlockType(), board, 0).getTilePosition();

        for (Point p : points) {
            Pane pane = (Pane) nodes.stream()
                    .filter(child -> child.getLayoutX() / Board.TILE_SIZE == p.getX()
                            && (child.getLayoutY() / Board.TILE_SIZE) == p.getY())
                    .findFirst()
                    .orElse(null);

            if (pane != null) {
                pane.setStyle("-fx-background-color: " + tile.getColor() + ";"
                        + "-fx-border-color: black");
            }
        }

        this.setCenter(rootPane);
    }
}
