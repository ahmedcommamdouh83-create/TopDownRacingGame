package topdownracegame;

import javafx.application.Application;
import ui.RacingApp;

/**
 * Entry point. It is kept as a plain class (not extending Application),
 * which avoids the "JavaFX runtime components are missing" error in NetBeans.
 */
public class TopDownRaceGame {

    public static void main(String[] args) {
        Application.launch(RacingApp.class, args);
    }
}
