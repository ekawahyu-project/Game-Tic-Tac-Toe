import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;

import java.util.function.BiConsumer;

public class BoardView extends GridPane {

    private static final int SIZE = 3;
    private final Label[][] cells = new Label[SIZE][SIZE];
    private BiConsumer<Integer, Integer> onCellClicked;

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
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                char v = game.cellAt(row, col);
                Label cell = cells[row][col];

                cell.setText(v == GameLogic.EMPTY ? "" : String.valueOf(v));
                cell.getStyleClass().removeAll("mark-x", "mark-o", "win-cell");

                if (v == GameLogic.PLAYER_X) cell.getStyleClass().add("mark-x");
                else if (v == GameLogic.PLAYER_O) cell.getStyleClass().add("mark-o");
            }
        }

        int[][] winLine = game.getWinLine();
        if (winLine != null) {
            for (int[] pos : winLine) {
                cells[pos[0]][pos[1]].getStyleClass().add("win-cell");
            }
        }
    }
}