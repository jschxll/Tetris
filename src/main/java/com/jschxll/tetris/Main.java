package com.jschxll.tetris;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Objects;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        BorderPane mainPane = new BorderPane();
        Scene mainScene = new Scene(mainPane);

        NextTilePane nextTilePane = new NextTilePane();
        Board board = new Board(nextTilePane);

        String path = Objects.requireNonNull(getClass().getResource("Tetris.mp3")).toString();
        AudioClip clip = new AudioClip(path);
        clip.setCycleCount(AudioClip.INDEFINITE);
        clip.play();

        StackPane mainView = new StackPane();

        Timeline timeline = new Timeline();
        restartGame(timeline, board, mainView, mainPane, nextTilePane);

        mainPane.setCenter(mainView);
        mainPane.setRight(nextTilePane);

        stage.setScene(mainScene);
        stage.setResizable(false);
        stage.show();
    }

    private void restartGame(Timeline timeline, Board board, StackPane mainView, BorderPane mainPane,
            NextTilePane nextTilePane) {

        if (!timeline.getKeyFrames().isEmpty()) {
            timeline.getKeyFrames().clear();
            mainView.getChildren().clear();
        }

        board.addBlock();

        timeline.getKeyFrames().add(new KeyFrame(Duration.seconds(0.25), e -> {
            if (!board.isGameOver())
                board.play();
            else {
                timeline.stop();

                // Add blur effect
                BoxBlur blur = new BoxBlur(5, 5, 3);
                board.setEffect(blur);

                // Create overlay for Game Over text
                StackPane overlay = new StackPane();
                overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
                overlay.setPrefSize(mainView.getWidth(), mainView.getHeight());

                Label gameOverLabel = new Label("GAME OVER!");
                gameOverLabel.setTextFill(Color.WHITE);

                Font font = Font.loadFont(
                        getClass().getResourceAsStream("PressStart2P-Regular.ttf"), 20);

                gameOverLabel.setFont(font);

                // Add restart Button
                Button restartButton = new Button("Play again");
                restartButton.setOnMouseClicked(
                        ev -> restartGame(timeline, new Board(nextTilePane), mainView, mainPane, nextTilePane));

                Font buttonFont = new Font(font.getName(), 15);
                restartButton.setFont(buttonFont);

                VBox overlayItems = new VBox(gameOverLabel, restartButton);
                overlayItems.setAlignment(Pos.CENTER);

                overlay.getChildren().add(overlayItems);
                mainView.getChildren().addAll(overlay);
                overlay.toFront();
            }
        }));

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        mainView.getChildren().add(board);
    }

    public static void main(String[] args) {
        launch();
    }
}