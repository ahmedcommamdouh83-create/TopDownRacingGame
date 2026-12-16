package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import model.Vehicle;
import model.VehicleType;

/** Scene 1: each player picks a vehicle, the number of laps is chosen, then Start Race. */
public class SelectionScreen {

    private static final double MAX_SPEED_SCALE = 400;
    private static final double MAX_ACCEL_SCALE = 260;
    private static final double MAX_HANDLING_SCALE = 240;

    private final Scene scene;

    private class PlayerCard {
        final VBox box = new VBox(10);
        final TextField nameField = new TextField();
        final ComboBox<VehicleType> vehicleBox = new ComboBox<>();
        final Canvas preview = new Canvas(220, 90);
        final ProgressBar speedBar = new ProgressBar();
        final ProgressBar accelBar = new ProgressBar();
        final ProgressBar handlingBar = new ProgressBar();
        final Label speedValue = new Label();
        final Label accelValue = new Label();
        final Label handlingValue = new Label();
        final Label special = new Label();
        final Color color;

        PlayerCard(String title, String defaultName, VehicleType defaultType, Color color,
                   String accent, String controls) {
            this.color = color;
            Label header = new Label(title);
            header.setStyle("-fx-text-fill: " + accent + "; -fx-font-size: 22px; -fx-font-weight: bold;");

            nameField.setText(defaultName);
            nameField.setMaxWidth(220);
            nameField.setStyle("-fx-font-size: 14px;");

            vehicleBox.getItems().addAll(VehicleType.values());
            vehicleBox.setValue(defaultType);
            vehicleBox.setMaxWidth(220);
            vehicleBox.setStyle("-fx-font-size: 14px;");
            vehicleBox.setOnAction(e -> refresh());

            GridPane stats = new GridPane();
            stats.setHgap(8);
            stats.setVgap(6);
            addStat(stats, 0, "Top speed", speedBar, speedValue, accent);
            addStat(stats, 1, "Acceleration", accelBar, accelValue, accent);
            addStat(stats, 2, "Handling", handlingBar, handlingValue, accent);

            special.setWrapText(true);
            special.setMaxWidth(260);
            special.setStyle("-fx-text-fill: #ffd740; -fx-font-size: 12px; -fx-font-style: italic;");

            Label controlsLabel = new Label(controls);
            controlsLabel.setStyle("-fx-text-fill: #90a4ae; -fx-font-size: 12px;");
            controlsLabel.setWrapText(true);
            controlsLabel.setMaxWidth(300);

            box.getChildren().addAll(header, label("Name"), nameField, label("Vehicle"), vehicleBox,
                    preview, stats, special, controlsLabel);
            box.setAlignment(Pos.TOP_CENTER);
            box.setPadding(new Insets(20));
            box.setPrefWidth(360);
            box.setStyle("-fx-background-color: rgba(255,255,255,0.07); -fx-background-radius: 16;"
                    + "-fx-border-color: " + accent + "; -fx-border-radius: 16; -fx-border-width: 2;");
            refresh();
        }

        private void addStat(GridPane grid, int row, String name, ProgressBar bar, Label value, String accent) {
            Label l = new Label(name);
            l.setStyle("-fx-text-fill: white; -fx-font-size: 13px;");
            l.setMinWidth(90);
            bar.setPrefWidth(140);
            bar.setStyle("-fx-accent: " + accent + ";");
            value.setStyle("-fx-text-fill: #cfd8dc; -fx-font-size: 12px;");
            grid.add(l, 0, row);
            grid.add(bar, 1, row);
            grid.add(value, 2, row);
        }

        void refresh() {
            VehicleType type = vehicleBox.getValue();
            Vehicle v = type.sample();
            speedBar.setProgress(v.getMaxSpeed() / MAX_SPEED_SCALE);
            accelBar.setProgress(v.getAcceleration() / MAX_ACCEL_SCALE);
            handlingBar.setProgress(v.getHandling() / MAX_HANDLING_SCALE);
            speedValue.setText(String.valueOf((int) (v.getMaxSpeed() * 0.6)) + " km/h");
            accelValue.setText(String.valueOf((int) v.getAcceleration()));
            handlingValue.setText(String.valueOf((int) v.getHandling()));
            special.setText("Special: " + v.getSpecialEffect());

            GraphicsContext gc = preview.getGraphicsContext2D();
            gc.clearRect(0, 0, preview.getWidth(), preview.getHeight());
            gc.setFill(Color.web("#4b4f54"));
            gc.fillRoundRect(10, 15, 200, 60, 20, 20);
            gc.setStroke(Color.color(1, 1, 1, 0.5));
            gc.setLineDashes(14, 10);
            gc.setLineWidth(2);
            gc.strokeLine(20, 45, 200, 45);
            gc.setLineDashes((double[]) null);
            VehicleRenderer.draw(gc, type, color, 110, 45, 0, 2.0, false, 0);
        }

        String getName(String fallback) {
            String text = nameField.getText() == null ? "" : nameField.getText().trim();
            return text.isEmpty() ? fallback : text;
        }
    }

    private static Label label(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #cfd8dc; -fx-font-size: 12px;");
        return l;
    }

    public SelectionScreen(RacingApp app) {
        Label title = new Label("TOP-DOWN RACING");
        title.setStyle("-fx-text-fill: #ffd740; -fx-font-size: 42px; -fx-font-weight: bold;");
        Label subtitle = new Label("Choose your vehicles, pick the laps and race!");
        subtitle.setStyle("-fx-text-fill: #cfd8dc; -fx-font-size: 15px;");

        PlayerCard card1 = new PlayerCard("PLAYER 1", "Player 1", VehicleType.SPORTS_CAR,
                Color.web("#e53935"), "#ff5252", "Controls: W accelerate, S brake/reverse, A / D steer");
        PlayerCard card2 = new PlayerCard("PLAYER 2", "Player 2", VehicleType.TRUCK,
                Color.web("#1e88e5"), "#448aff", "Controls: Up accelerate, Down brake/reverse, Left / Right steer");

        ComboBox<Integer> lapsBox = new ComboBox<>();
        lapsBox.getItems().addAll(1, 3, 5);
        lapsBox.setValue(3);
        lapsBox.setStyle("-fx-font-size: 16px;");
        Label lapsLabel = new Label("Laps");
        lapsLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        Button start = new Button("START RACE");
        start.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-padding: 12 40 12 40;"
                + "-fx-background-color: linear-gradient(#ffd740, #ffab00); -fx-text-fill: #212121;"
                + "-fx-background-radius: 30; -fx-cursor: hand;");
        start.setOnAction(e -> app.startRace(new RaceSettings(
                card1.getName("Player 1"), card1.vehicleBox.getValue(),
                card2.getName("Player 2"), card2.vehicleBox.getValue(),
                lapsBox.getValue())));

        Label tips = new Label("Hit BOOST pads and collect STARS. Avoid cones, barrels, rocks and oil!");
        tips.setStyle("-fx-text-fill: #90a4ae; -fx-font-size: 12px;");

        VBox middle = new VBox(16, lapsLabel, lapsBox, start, tips);
        middle.setAlignment(Pos.CENTER);
        middle.setPrefWidth(300);
        tips.setWrapText(true);
        tips.setMaxWidth(260);

        HBox cards = new HBox(30, card1.box, middle, card2.box);
        cards.setAlignment(Pos.CENTER);

        VBox root = new VBox(14, title, subtitle, cards);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: radial-gradient(center 50% 30%, radius 80%, #2e4d3a, #10201a);");

        scene = new Scene(root, RacingApp.WIDTH, RacingApp.HEIGHT);
    }

    public Scene getScene() {
        return scene;
    }
}
