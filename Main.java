import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    private final GameLogic game = new GameLogic();
    private final SoundManager soundManager = new SoundManager();
    private GalaxyBackground galaxyBg;
    private BoardView boardView;
    private Label turnLabel;
    private Label scoreLabel;

    private int scoreX = 0, scoreO = 0, scoreDraw = 0;

    @Override
    public void start(Stage stage) {
        galaxyBg = new GalaxyBackground(480, 620);

        Label title = new Label("GAME TIC TAC TOE");
        title.getStyleClass().add("title");

        turnLabel = new Label();
        turnLabel.getStyleClass().add("turn-label");

        boardView = new BoardView();
        boardView.setOnCellClicked(this::handleCellClick);

        scoreLabel = new Label();
        scoreLabel.getStyleClass().add("score-label");

        Button restartButton = new Button("RESTART");
        restartButton.getStyleClass().add("neon-button");
        restartButton.setOnAction(e -> restartGame());

        VBox footer = new VBox(14, scoreLabel, restartButton);
        footer.setAlignment(Pos.CENTER);

        StackPane boardContainer = new StackPane(boardView);
        boardContainer.setAlignment(Pos.CENTER);
        boardContainer.setMinHeight(160);
        VBox.setVgrow(boardContainer, Priority.ALWAYS);

        Runnable keepBoardSquare = () -> {
            double size = Math.min(boardContainer.getWidth(), boardContainer.getHeight());
            if (size > 0) {
                boardView.setPrefSize(size, size);
                boardView.setMaxSize(size, size);
            }
        };
        boardContainer.widthProperty().addListener((obs, o, n) -> keepBoardSquare.run());
        boardContainer.heightProperty().addListener((obs, o, n) -> keepBoardSquare.run());

        VBox root = new VBox(16, title, turnLabel, boardContainer, footer);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.getStyleClass().add("root");
        root.setStyle("-fx-background-color: transparent;");

        StackPane mainContainer = new StackPane(galaxyBg, root);
        mainContainer.setAlignment(Pos.CENTER);

        Scene scene = new Scene(mainContainer, 480, 620);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

        stage.widthProperty().addListener((obs, oldW, newW) -> {
            galaxyBg.setWidth(newW.doubleValue());
        });
        stage.heightProperty().addListener((obs, oldH, newH) -> {
            galaxyBg.setHeight(newH.doubleValue());
        });

        stage.setTitle("TIC-TAC-TOE");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.setMinWidth(400);
        stage.setMinHeight(560);
        stage.show();

        refreshView();
    }

    private void handleCellClick(int row, int col) {
        if (game.isGameOver()) return;
        if (!game.play(row, col)) return;

        soundManager.playClick();

        if (game.isGameOver()) {
            if (game.isDraw()) {
                scoreDraw++;
                soundManager.playDraw();
            } else {
                if (game.getWinner() == GameLogic.PLAYER_X) scoreX++;
                else scoreO++;
                soundManager.playWin();
            }
        }
        refreshView();
    }

    private void restartGame() {
        game.reset();
        refreshView();
    }

    private void refreshView() {
        boardView.render(game);

        turnLabel.getStyleClass().removeAll("turn-x", "turn-o", "turn-draw");
        if (game.isGameOver()) {
            if (game.isDraw()) {
                turnLabel.setText("DRAW GAME");
                turnLabel.getStyleClass().add("turn-draw");
            } else {
                turnLabel.setText(game.getWinner() + " WINS!");
                turnLabel.getStyleClass().add(game.getWinner() == GameLogic.PLAYER_X ? "turn-x" : "turn-o");
            }
        } else {
            turnLabel.setText(game.getCurrentPlayer() + " TURN");
            turnLabel.getStyleClass().add(game.getCurrentPlayer() == GameLogic.PLAYER_X ? "turn-x" : "turn-o");
        }

        scoreLabel.setText("X: " + scoreX + "    O: " + scoreO + "    DRAW: " + scoreDraw);
    }

}