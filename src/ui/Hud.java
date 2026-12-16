package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.Player;
import model.Vehicle;
import track.RaceManager;

/** Heads-up display: lap, vehicle, speed, bonus counter for each player and the race timer. */
public class Hud {

    public static final double HEIGHT = 64;

    private final HBox root = new HBox();
    private final PlayerPanel panel1;
    private final PlayerPanel panel2;
    private final Label timerLabel = new Label("00:00.00");
    private final Label hintLabel = new Label("F3: debug");

    private static class PlayerPanel {
        final VBox box = new VBox(3);
        final Label title = new Label();
        final Label lap = new Label();
        final Label checkpoint = new Label();
        final Label bonus = new Label();
        final ProgressBar speedBar = new ProgressBar(0);
        final Label speed = new Label();
        double bonusPulse;
        int lastBonus;

        PlayerPanel(Player player, String accent) {
            title.setText(player.getName() + "  -  " + player.getVehicle().getName());
            title.setStyle("-fx-text-fill: " + accent + "; -fx-font-size: 14px; -fx-font-weight: bold;");
            String info = "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;";
            lap.setStyle(info);
            checkpoint.setStyle("-fx-text-fill: #b0bec5; -fx-font-size: 12px;");
            speed.setStyle(info);
            speedBar.setPrefWidth(150);
            speedBar.setStyle("-fx-accent: " + accent + ";");
            HBox line = new HBox(12, lap, checkpoint, bonus);
            line.setAlignment(Pos.CENTER_LEFT);
            HBox speedLine = new HBox(8, speedBar, speed);
            speedLine.setAlignment(Pos.CENTER_LEFT);
            box.getChildren().addAll(title, line, speedLine);
        }

        void update(Player player, RaceManager race, double dt) {
            Vehicle v = player.getVehicle();
            int shownLap = Math.min(v.getLap() + 1, race.getTotalLaps());
            lap.setText("Lap " + shownLap + "/" + race.getTotalLaps());
            checkpoint.setText("CP " + v.getCurrentCheckpoint() + "/"
                    + race.getTrack().getCheckpoints().size());
            if (v.getBonusCount() != lastBonus) {
                lastBonus = v.getBonusCount();
                bonusPulse = 0.6;
            }
            bonusPulse = Math.max(0, bonusPulse - dt);
            double size = 13 + bonusPulse * 10;
            bonus.setText("★ " + v.getBonusCount());
            bonus.setStyle("-fx-text-fill: #ffd740; -fx-font-weight: bold; -fx-font-size: " + size + "px;");
            double absSpeed = Math.abs(v.getSpeed());
            speedBar.setProgress(Math.min(1, absSpeed / (v.getMaxSpeed() * 1.45)));
            String extra = v.isBoosted() ? "  BOOST" : (v.isSliding() ? "  SLIDING" : "");
            speed.setText((int) Math.round(absSpeed * 0.6) + " km/h" + extra);
        }
    }

    public Hud(Player p1, Player p2, Runnable onBackToMenu) {
        panel1 = new PlayerPanel(p1, "#ff5252");
        panel2 = new PlayerPanel(p2, "#448aff");

        timerLabel.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold; "
                + "-fx-font-family: 'Consolas', 'Monospaced';");
        hintLabel.setStyle("-fx-text-fill: #78909c; -fx-font-size: 11px;");

        Button menuButton = new Button("Back to Menu");
        menuButton.setFocusTraversable(false);    // keyboard keys stay for the players
        menuButton.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 2 10 2 10;"
                + "-fx-background-color: #455a64; -fx-text-fill: white; -fx-background-radius: 10;"
                + "-fx-cursor: hand;");
        menuButton.setOnAction(e -> onBackToMenu.run());
        HBox bottomLine = new HBox(10, hintLabel, menuButton);
        bottomLine.setAlignment(Pos.CENTER);

        VBox center = new VBox(0, new Label(), timerLabel, bottomLine);
        ((Label) center.getChildren().get(0)).setText("RACE TIME");
        center.getChildren().get(0).setStyle("-fx-text-fill: #90a4ae; -fx-font-size: 11px;");
        center.setAlignment(Pos.CENTER);

        Region left = new Region();
        Region right = new Region();
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        BorderPane p2Wrapper = new BorderPane(panel2.box);
        panel2.box.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().addAll(panel1.box, left, center, right, p2Wrapper);
        root.setPadding(new Insets(6, 16, 6, 16));
        root.setPrefHeight(HEIGHT);
        root.setMinHeight(HEIGHT);
        root.setMaxHeight(HEIGHT);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #263238, #11171b);"
                + "-fx-border-color: #ffd740; -fx-border-width: 0 0 2 0;");
    }

    public void update(RaceManager race, double dt) {
        panel1.update(race.getPlayers().get(0), race, dt);
        panel2.update(race.getPlayers().get(1), race, dt);
        timerLabel.setText(formatTime(race.getRaceTime()));
    }

    public static String formatTime(double seconds) {
        int minutes = (int) (seconds / 60);
        double rest = seconds - minutes * 60;
        return String.format("%02d:%05.2f", minutes, rest);
    }

    public HBox getNode() {
        return root;
    }
}
