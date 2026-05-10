package si.display;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import ucd.comp2011j.engine.GameManager;
import si.model.FroggerGame;
import ucd.comp2011j.engine.ScoreKeeper;

public class ApplicationStart  extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        StackPane root = new StackPane();
        Scene scene = new Scene(root, FroggerGame.SCREEN_WIDTH, FroggerGame.SCREEN_HEIGHT);
        PlayerListener playerListener = new PlayerListener();
        playerListener.setListeners(scene);
        MenuListener menuListener = new MenuListener();
        menuListener.setListeners(scene);
        primaryStage.setTitle("Frogger");
        FroggerGame game = new FroggerGame(playerListener);
        boolean debug = getParameters().getUnnamed().stream()
                .anyMatch(s -> "debug".equalsIgnoreCase(s) || "--debug".equalsIgnoreCase(s));
        if (debug) {
            game.setDebugMode(true);
        }
        FroggerGameScreen gameScreen = new FroggerGameScreen(game);
        MenuScreen menuScreen = new MenuScreen();
        ScoreKeeper scoreKeeper = new ScoreKeeper("scores.txt");
        GameManager mmm = new GameManager(game, root, menuListener, menuScreen,new AboutScreen(),new ScoreScreen(scoreKeeper), gameScreen, scoreKeeper);
        menuScreen.paint();
        primaryStage.setScene(scene);
        primaryStage.show();
        mmm.run();
    }
}
