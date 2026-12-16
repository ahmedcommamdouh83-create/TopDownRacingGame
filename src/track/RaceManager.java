package track;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Player;
import model.Vehicle;

/**
 * The race rules: countdown, moving the vehicles, collisions with track objects,
 * checkpoints, laps and the winner. No JavaFX here.
 */
public class RaceManager {

    public static final double COUNTDOWN_SECONDS = 3.0;
    private static final double GRASS_GRIP = 0.45;
    private static final double VEHICLE_HITBOX = 26;
    private static final double SCREEN_MARGIN = 14;
    private static final double CAR_HALF_SIZE = 12;

    private final Track track;
    private final List<Player> players;
    private final int totalLaps;

    private RaceState state = RaceState.COUNTDOWN;
    private double countdownLeft = COUNTDOWN_SECONDS;
    private double goTimer;
    private double raceTime;
    private Player winner;

    private final Map<TrackObject, Set<Vehicle>> contacts = new HashMap<>();
    private final List<GameEvent> events = new ArrayList<>();

    public RaceManager(Track track, List<Player> players, int totalLaps) {
        this.track = track;
        this.players = new ArrayList<>(players);
        this.totalLaps = totalLaps;
    }

    public void update(double dt) {
        dt = Math.min(dt, 0.05);   // avoid big jumps if a frame was slow

        for (TrackObject object : track.getObjects()) {
            object.update(dt);
        }

        switch (state) {
            case COUNTDOWN:
                countdownLeft -= dt;
                if (countdownLeft <= 0) {
                    countdownLeft = 0;
                    state = RaceState.RACING;
                    goTimer = 0.8;
                }
                break;
            case RACING:
                raceTime += dt;
                goTimer = Math.max(0, goTimer - dt);
                for (Player p : players) {
                    updatePlayer(p, dt);
                    if (state == RaceState.FINISHED) {
                        break;
                    }
                }
                if (state == RaceState.RACING) {
                    separateVehicles();
                }
                break;
            default:
                break;
        }
    }

    private void updatePlayer(Player player, double dt) {
        Vehicle v = player.getVehicle();
        v.setSurfaceGrip(track.isOnRoad(v.getX(), v.getY()) ? 1.0 : GRASS_GRIP);
        v.update(dt);
        keepOnTrack(v);
        keepInsideScreen(v);

        Hitbox box = getHitbox(v);

        // every track object is handled the same way: no type checks
        for (TrackObject object : track.getObjects()) {
            Set<Vehicle> touching = contacts.computeIfAbsent(object, k -> new HashSet<>());
            boolean overlap = object.isActive() && object.getHitbox().intersects(box);
            if (overlap && !touching.contains(v)) {
                touching.add(v);
                object.applyEffect(v);
                events.add(new GameEvent(object.getKind().getEventType(),
                        object.getX(), object.getY(), player));
            } else if (!overlap) {
                touching.remove(v);
            }
        }

        checkProgress(player, box);
    }

    private void checkProgress(Player player, Hitbox box) {
        Vehicle v = player.getVehicle();
        List<Checkpoint> checkpoints = track.getCheckpoints();
        int next = v.getCurrentCheckpoint();

        if (next < checkpoints.size()) {
            if (checkpoints.get(next).getArea().intersects(box)) {
                v.nextCheckpoint();
            }
        } else if (track.getFinishLine().intersects(box)) {
            // all checkpoints passed in order and now the finish line: the lap counts
            v.completeLap();
            events.add(new GameEvent(EventType.LAP, v.getX(), v.getY(), player));
            if (v.getLap() >= totalLaps && winner == null) {
                winner = player;
                player.setFinishTime(raceTime);
                state = RaceState.FINISHED;
            }
        }
    }

    /**
     * The road is surrounded by walls: if the vehicle tries to leave the road,
     * it is pushed back to the edge and slowed down.
     */
    private void keepOnTrack(Vehicle v) {
        double x = v.getX();
        double y = v.getY();
        double limit = Track.ROAD_HALF_WIDTH - CAR_HALF_SIZE;
        double sd = track.signedDistanceToCenterLine(x, y);
        if (Math.abs(sd) <= limit) {
            return;
        }
        // direction that points away from the centre line
        double h = 0.5;
        double gx = (track.signedDistanceToCenterLine(x + h, y) - track.signedDistanceToCenterLine(x - h, y)) / (2 * h);
        double gy = (track.signedDistanceToCenterLine(x, y + h) - track.signedDistanceToCenterLine(x, y - h)) / (2 * h);
        double length = Math.hypot(gx, gy);
        if (length < 1e-6) {
            return;
        }
        gx /= length;
        gy /= length;
        double outside = sd - Math.signum(sd) * limit;
        v.setPosition(x - gx * outside, y - gy * outside);
        v.scrapeWall();
    }

    private void keepInsideScreen(Vehicle v) {
        double x = v.getX();
        double y = v.getY();
        double clampedX = Math.max(SCREEN_MARGIN, Math.min(Track.WIDTH - SCREEN_MARGIN, x));
        double clampedY = Math.max(SCREEN_MARGIN, Math.min(Track.HEIGHT - SCREEN_MARGIN, y));
        if (clampedX != x || clampedY != y) {
            v.setPosition(clampedX, clampedY);
            v.hitWall();
        }
    }

    /** Stops the two vehicles from driving through each other. */
    private void separateVehicles() {
        for (int i = 0; i < players.size(); i++) {
            for (int j = i + 1; j < players.size(); j++) {
                Vehicle a = players.get(i).getVehicle();
                Vehicle b = players.get(j).getVehicle();
                double dx = b.getX() - a.getX();
                double dy = b.getY() - a.getY();
                double dist = Math.hypot(dx, dy);
                double minDist = 24;
                if (dist < minDist && dist > 0.001) {
                    double push = (minDist - dist) / 2;
                    double nx = dx / dist;
                    double ny = dy / dist;
                    a.setPosition(a.getX() - nx * push, a.getY() - ny * push);
                    b.setPosition(b.getX() + nx * push, b.getY() + ny * push);
                }
            }
        }
    }

    public Hitbox getHitbox(Vehicle v) {
        return Hitbox.centered(v.getX(), v.getY(), VEHICLE_HITBOX, VEHICLE_HITBOX);
    }

    /** Returns the events of the last frames and clears the list. */
    public List<GameEvent> pollEvents() {
        List<GameEvent> copy = new ArrayList<>(events);
        events.clear();
        return copy;
    }

    public boolean isRacing() { return state == RaceState.RACING; }
    public RaceState getState() { return state; }
    public double getCountdownLeft() { return countdownLeft; }
    public double getGoTimer() { return goTimer; }
    public double getRaceTime() { return raceTime; }
    public Player getWinner() { return winner; }
    public int getTotalLaps() { return totalLaps; }
    public Track getTrack() { return track; }
    public List<Player> getPlayers() { return Collections.unmodifiableList(players); }
}
