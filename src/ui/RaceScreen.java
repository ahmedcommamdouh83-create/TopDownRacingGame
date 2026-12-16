package ui;

import java.util.ArrayList;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import model.Player;
import model.Vehicle;
import model.VehicleType;
import scenery.Scenery;
import track.GameEvent;
import track.RaceManager;
import track.RaceState;
import track.Track;
import track.TrackObject;

/** Scene 2: the race itself, with the game loop (AnimationTimer). */
public class RaceScreen {

    private static final Color PLAYER1_COLOR = Color.web("#e53935");
    private static final Color PLAYER2_COLOR = Color.web("#1e88e5");

    private final RacingApp app;
    private final RaceSettings settings;
    private final Track track = new Track();
    private final Scenery scenery = new Scenery(track);
    private final RaceManager race;
    private final Player player1;
    private final Player player2;

    private final Canvas background = new Canvas(Track.WIDTH, Track.HEIGHT);
    private final Canvas foreground = new Canvas(Track.WIDTH, Track.HEIGHT);
    private final EffectsLayer effects = new EffectsLayer();
    private final InputHandler input = new InputHandler();
    private final Hud hud;
    private final WinnerOverlay winnerOverlay;
    private final Scene scene;

    private AnimationTimer timer;
    private long lastTime = -1;
    private double time;
    private boolean debug;

    public RaceScreen(RacingApp app, RaceSettings settings) {
        this.app = app;
        this.settings = settings;

        player1 = createPlayer(1, settings.getPlayer1Name(), settings.getPlayer1Vehicle(), 0);
        player2 = createPlayer(2, settings.getPlayer2Name(), settings.getPlayer2Vehicle(), 1);
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        race = new RaceManager(track, players, settings.getLaps());

        TrackRenderer.drawBackground(background.getGraphicsContext2D(), track, scenery);

        hud = new Hud(player1, player2, this::backToMenu);
        winnerOverlay = new WinnerOverlay(this::restart, this::backToMenu);

        Pane gameArea = new Pane(background, foreground);
        gameArea.setPrefSize(Track.WIDTH, Track.HEIGHT);
        StackPane center = new StackPane(gameArea, winnerOverlay.getNode());

        BorderPane root = new BorderPane();
        root.setTop(hud.getNode());
        root.setCenter(center);
        root.setStyle("-fx-background-color: #11171b;");

        scene = new Scene(root, RacingApp.WIDTH, RacingApp.HEIGHT);
        input.attach(scene);
        input.setDebugToggle(() -> debug = !debug);
    }

    private Player createPlayer(int number, String name, VehicleType type, int startIndex) {
        Vehicle vehicle = type.create(track.getStartX(startIndex), track.getStartY(startIndex),
                Track.START_HEADING);
        return new Player(number, name, type, vehicle);
    }

    public void start() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastTime < 0) {
                    lastTime = now;
                    return;
                }
                double dt = (now - lastTime) / 1_000_000_000.0;
                lastTime = now;
                frame(dt);
            }
        };
        timer.start();
    }

    private void frame(double dt) {
        time += dt;
        if (race.isRacing()) {
            readControls();
        }
        race.update(dt);

        for (GameEvent event : race.pollEvents()) {
            effects.spawn(event);
        }
        for (Player p : race.getPlayers()) {
            Vehicle v = p.getVehicle();
            if (race.isRacing()) {
                effects.trail(v.getX(), v.getY(), v.getHeading(), v.isBoosted(), v.isSliding());
            }
        }
        effects.update(dt);

        render();
        hud.update(race, dt);

        if (race.getState() == RaceState.FINISHED && !winnerOverlay.isShowing()) {
            winnerOverlay.show(race);
        }
    }

    private void readControls() {
        applyControls(player1.getVehicle(), KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D);
        applyControls(player2.getVehicle(), KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT);
    }

    private void applyControls(Vehicle v, KeyCode up, KeyCode down, KeyCode left, KeyCode right) {
        if (input.isDown(up)) {
            v.accelerate();
        }
        if (input.isDown(down)) {
            v.brake();
        }
        if (input.isDown(left)) {
            v.steerLeft();
        }
        if (input.isDown(right)) {
            v.steerRight();
        }
    }

    private void render() {
        GraphicsContext gc = foreground.getGraphicsContext2D();
        gc.clearRect(0, 0, Track.WIDTH, Track.HEIGHT);

        scenery.drawAnimated(gc, time);
        for (TrackObject object : track.getObjects()) {
            ObjectRenderer.draw(gc, object, time);
        }
        if (debug) {
            TrackRenderer.drawDebug(gc, track);
        }

        drawPlayer(gc, player1, PLAYER1_COLOR, "P1");
        drawPlayer(gc, player2, PLAYER2_COLOR, "P2");
        effects.draw(gc);

        drawCountdown(gc);
    }

    private void drawPlayer(GraphicsContext gc, Player p, Color color, String tag) {
        Vehicle v = p.getVehicle();
        double heading = v.getHeading();
        if (v.isSliding()) {
            heading += Math.sin(time * 35) * 12;       // wobble while sliding
        }
        VehicleRenderer.draw(gc, p.getVehicleType(), color, v.getX(), v.getY(), heading, 1.0,
                v.isBoosted(), time);

        if (debug) {
            gc.setStroke(Color.YELLOW);
            gc.setLineWidth(1);
            track.Hitbox box = race.getHitbox(v);
            gc.strokeRect(box.getX(), box.getY(), box.getWidth(), box.getHeight());
        }

        gc.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.color(0, 0, 0, 0.55));
        gc.fillRoundRect(v.getX() - 12, v.getY() - 34, 24, 15, 6, 6);
        gc.setFill(color.brighter());
        gc.fillText(tag, v.getX(), v.getY() - 23);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void drawCountdown(GraphicsContext gc) {
        String text = null;
        double progress = 0;
        if (race.getState() == RaceState.COUNTDOWN) {
            double left = race.getCountdownLeft();
            text = String.valueOf((int) Math.ceil(left));
            progress = Math.ceil(left) - left;          // 0 -> 1 inside each second
        } else if (race.getGoTimer() > 0) {
            text = "GO!";
            progress = 1 - race.getGoTimer() / 0.8;
        }
        if (text == null) {
            return;
        }
        double size = 120 + progress * 60;
        double alpha = Math.max(0, 1 - progress * 0.7);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, size));
        gc.setFill(Color.color(0, 0, 0, alpha * 0.5));
        gc.fillText(text, Track.WIDTH / 2 + 5, Track.HEIGHT / 2 + size / 3 + 5);
        gc.setFill("GO!".equals(text) ? Color.color(0.3, 1, 0.4, alpha) : Color.color(1, 0.85, 0.2, alpha));
        gc.fillText(text, Track.WIDTH / 2, Track.HEIGHT / 2 + size / 3);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void stop() {
        if (timer != null) {
            timer.stop();
        }
        input.clear();
    }

    private void restart() {
        stop();
        app.startRace(settings);
    }

    private void backToMenu() {
        stop();
        app.showMenu();
    }

    public Scene getScene() {
        return scene;
    }
}
