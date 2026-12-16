package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Player;
import track.RaceManager;

/** The popup shown at the end: winner name, race time, Restart and Back to Menu. */
public class WinnerOverlay {

    private final StackPane root = new StackPane();
    private final Label nameLabel = new Label();
    private final Label vehicleLabel = new Label();
    private final Label timeLabel = new Label();
    private final Label bonusLabel = new Label();

    public WinnerOverlay(Runnable onRestart, Runnable onMenu) {
        Label title = new Label("WINNER!");
        title.setStyle("-fx-text-fill: #ffd740; -fx-font-size: 46px; -fx-font-weight: bold;");
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 30px; -fx-font-weight: bold;");
        vehicleLabel.setStyle("-fx-text-fill: #b0bec5; -fx-font-size: 16px;");
        timeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px;");
        bonusLabel.setStyle("-fx-text-fill: #ffd740; -fx-font-size: 15px;");

        Button restart = new Button("Restart");
        Button menu = new Button("Back to Menu");
        String buttonStyle = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 8 26 8 26;"
                + "-fx-background-radius: 20; -fx-cursor: hand;";
        restart.setStyle(buttonStyle + "-fx-background-color: #ffd740; -fx-text-fill: #212121;");
        menu.setStyle(buttonStyle + "-fx-background-color: #455a64; -fx-text-fill: white;");
        restart.setOnAction(e -> onRestart.run());
        menu.setOnAction(e -> onMenu.run());

        javafx.scene.layout.HBox buttons = new javafx.scene.layout.HBox(16, restart, menu);
        buttons.setAlignment(Pos.CENTER);

        VBox card = new VBox(10, title, nameLabel, vehicleLabel, timeLabel, bonusLabel, buttons);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28, 50, 28, 50));
        card.setMaxSize(520, 340);
        card.setStyle("-fx-background-color: rgba(20,28,34,0.95); -fx-background-radius: 18;"
                + "-fx-border-color: #ffd740; -fx-border-width: 3; -fx-border-radius: 18;");

        root.getChildren().add(card);
        root.setStyle("-fx-background-color: rgba(0,0,0,0.55);");
        root.setVisible(false);
    }

    public void show(RaceManager race) {
        Player winner = race.getWinner();
        nameLabel.setText(winner.getName());
        vehicleLabel.setText("Vehicle: " + winner.getVehicle().getName());
        timeLabel.setText("Total race time: " + Hud.formatTime(winner.getFinishTime()));
        Player p1 = race.getPlayers().get(0);
        Player p2 = race.getPlayers().get(1);
        bonusLabel.setText("Stars collected  -  " + p1.getName() + ": " + p1.getVehicle().getBonusCount()
                + "   |   " + p2.getName() + ": " + p2.getVehicle().getBonusCount());
        root.setVisible(true);
    }

    public boolean isShowing() {
        return root.isVisible();
    }

    public StackPane getNode() {
        return root;
    }
}
