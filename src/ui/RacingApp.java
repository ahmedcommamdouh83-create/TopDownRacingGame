package ui;

import javafx.application.Application;
import javafx.stage.Stage;
import track.Track;

/** The JavaFX application: switches between the selection scene and the race scene. */
public class RacingApp extends Application {

    public static final double WIDTH = Track.WIDTH;
    public static final double HEIGHT = Track.HEIGHT + Hud.HEIGHT;

    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        stage.setTitle("Top-Down Racing Game");
        stage.setResizable(false);
        showMenu();
        stage.show();
    }

    public void showMenu() {
        stage.setScene(new SelectionScreen(this).getScene());
    }

    public void startRace(RaceSettings settings) {
        RaceScreen raceScreen = new RaceScreen(this, settings);
        stage.setScene(raceScreen.getScene());
        raceScreen.start();
    }
}
