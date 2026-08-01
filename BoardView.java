import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.function.BiConsumer;

public class BoardView extends GridPane {

    private static final int SIZE = 3;
    private final Label[][] cells = new Label[SIZE][SIZE];
    private BiConsumer<Integer, Integer> onCellClicked;
    private Timeline winAnimationTimeline;

    public BoardView() {
        setHgap(10);
        setVgap(10);
        setPadding(new Insets(10));
        getStyleClass().add("board");

        setMaxWidth(Double.MAX_VALUE);
        setMaxHeight(Double.MAX_VALUE);

        setupColumnsAndRows();
        buildGrid();
    }

    private void setupColumnsAndRows() {
        for (int i = 0; i < SIZE; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(100.0 / SIZE);
            col.setHgrow(Priority.ALWAYS);
            getColumnConstraints().add(col);

            RowConstraints row = new RowConstraints();
            row.setPercentHeight(100.0 / SIZE);
            row.setVgrow(Priority.ALWAYS);
            getRowConstraints().add(row);
        }
    }

    private void buildGrid() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Label cell = new Label();
                cell.getStyleClass().add("cell");
                cell.setAlignment(javafx.geometry.Pos.CENTER);
                cell.setMaxWidth(Double.MAX_VALUE);
                cell.setMaxHeight(Double.MAX_VALUE);
                cell.widthProperty().addListener((obs, oldW, newW) -> {
                    double size = Math.max(20, newW.doubleValue() * 0.38);
                    cell.setStyle("-fx-font-size: " + size + "px;");
                });

                int r = row, c = col;
                cell.setOnMouseClicked(e -> {
                    if (onCellClicked != null) onCellClicked.accept(r, c);
                });

                StackPane wrapper = new StackPane(cell);
                wrapper.setMaxWidth(Double.MAX_VALUE);
                wrapper.setMaxHeight(Double.MAX_VALUE);
                GridPane.setHgrow(wrapper, Priority.ALWAYS);
                GridPane.setVgrow(wrapper, Priority.ALWAYS);

                add(wrapper, col, row);
                cells[row][col] = cell;
            }
        }
    }

    public void setOnCellClicked(BiConsumer<Integer, Integer> handler) {
        this.onCellClicked = handler;
    }

    public void render(GameLogic game) {
        if (winAnimationTimeline != null) {
            winAnimationTimeline.stop();
            winAnimationTimeline = null;
        }

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                char v = game.cellAt(row, col);
                Label cell = cells[row][col];
                String oldText = cell.getText();
                String newText = v == GameLogic.EMPTY ? "" : String.valueOf(v);

                cell.getStyleClass().removeAll("mark-x", "mark-o", "win-cell");
                cell.setEffect(null);

                if (!newText.isEmpty() && oldText.isEmpty()) {
                    cell.setText(newText);
                    playMarkAnimation(cell);
                } else {
                    cell.setText(newText);
                }

                if (v == GameLogic.PLAYER_X) cell.getStyleClass().add("mark-x");
                else if (v == GameLogic.PLAYER_O) cell.getStyleClass().add("mark-o");
            }
        }

        int[][] winLine = game.getWinLine();
        if (winLine != null) {
            for (int[] pos : winLine) {
                Label winCell = cells[pos[0]][pos[1]];
                winCell.getStyleClass().add("win-cell");
                playWinAnimation(winCell);
            }
        }
    }

    private void playMarkAnimation(Label cell) {
        cell.setOpacity(0);
        cell.setScaleX(0.3);
        cell.setScaleY(0.3);

        FadeTransition fade = new FadeTransition(Duration.millis(250), cell);
        fade.setFromValue(0);
        fade.setToValue(1);

        ScaleTransition scale = new ScaleTransition(Duration.millis(250), cell);
        scale.setFromX(0.3);
        scale.setFromY(0.3);
        scale.setToX(1.0);
        scale.setToY(1.0);

        fade.play();
        scale.play();
    }

    private void playWinAnimation(Label cell) {
        DropShadow glow = new DropShadow();
        glow.setColor(Color.rgb(242, 201, 76, 0.8));
        glow.setRadius(20);
        glow.setSpread(0.5);

        if (winAnimationTimeline == null) {
            winAnimationTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, 
                    new KeyValue(glow.radiusProperty(), 20),
                    new KeyValue(glow.spreadProperty(), 0.5)
                ),
                new KeyFrame(Duration.millis(600), 
                    new KeyValue(glow.radiusProperty(), 30),
                    new KeyValue(glow.spreadProperty(), 0.7)
                ),
                new KeyFrame(Duration.millis(1200), 
                    new KeyValue(glow.radiusProperty(), 20),
                    new KeyValue(glow.spreadProperty(), 0.5)
                )
            );
            winAnimationTimeline.setCycleCount(Timeline.INDEFINITE);
            winAnimationTimeline.play();
        }

        cell.setEffect(glow);
    }
}