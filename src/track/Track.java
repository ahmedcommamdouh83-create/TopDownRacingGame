package track;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The race circuit: a closed loop shaped like a rounded rectangle.
 * It stores the checkpoints, the finish line, the track objects and the start positions,
 * so none of this is hard-coded inside the vehicle classes.
 */
public class Track {

    public static final double WIDTH = 1200;
    public static final double HEIGHT = 650;

    // centre line of the road
    public static final double CENTER_X = 600;
    public static final double CENTER_Y = 325;
    public static final double HALF_WIDTH = 480;
    public static final double HALF_HEIGHT = 230;
    public static final double CORNER_RADIUS = 170;
    public static final double ROAD_HALF_WIDTH = 55;

    public static final double START_HEADING = 0;   // cars start facing right

    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<TrackObject> objects = new ArrayList<>();
    private final Hitbox finishLine;
    private final double[][] startPositions = {
        {520, 528},
        {460, 582}
    };

    public Track() {
        double roadTop = CENTER_Y - HALF_HEIGHT - ROAD_HALF_WIDTH;          // 40
        double roadBottom = CENTER_Y + HALF_HEIGHT + ROAD_HALF_WIDTH;       // 610
        double roadLeft = CENTER_X - HALF_WIDTH - ROAD_HALF_WIDTH;          // 65
        double roadRight = CENTER_X + HALF_WIDTH + ROAD_HALF_WIDTH;         // 1135
        double road = ROAD_HALF_WIDTH * 2;

        finishLine = new Hitbox(590, CENTER_Y + HALF_HEIGHT - ROAD_HALF_WIDTH, 20, road);

        // driving order: bottom straight to the right, up the right side, left along the top, down the left side
        checkpoints.add(new Checkpoint(0, new Hitbox(roadRight - road, 310, road, 30)));
        checkpoints.add(new Checkpoint(1, new Hitbox(785, roadTop, 30, road)));
        checkpoints.add(new Checkpoint(2, new Hitbox(385, roadTop, 30, road)));
        checkpoints.add(new Checkpoint(3, new Hitbox(roadLeft, 310, road, 30)));

        buildObjects(roadBottom);
    }

    private void buildObjects(double roadBottom) {
        // bottom straight
        objects.add(new Cone(690, 585));
        objects.add(new Cone(720, 530));
        objects.add(new Boost(820, 555));
        objects.add(new BonusStar(300, 555));
        objects.add(new BonusStar(255, 548));

        // bottom-right corner and right side
        objects.add(new Barrel(1040, 512));
        objects.add(new OilSpill(1080, 335));
        objects.add(new BonusStar(1105, 260));

        // top-right corner
        objects.add(new Rock(1015, 160));

        // top straight (driving left)
        objects.add(new BonusStar(840, 95));
        objects.add(new BonusStar(800, 95));
        objects.add(new BonusStar(760, 95));
        objects.add(new Barrel(650, 70));
        objects.add(new Cone(610, 125));
        objects.add(new Boost(520, 95));
        objects.add(new OilSpill(440, 110));

        // top-left corner and left side
        objects.add(new Rock(180, 150));
        objects.add(new Cone(105, 300));
        objects.add(new Cone(138, 360));
        objects.add(new BonusStar(124, 420));

        // bottom-left corner
        objects.add(new Boost(175, 500));
    }

    /** Signed distance from the centre line (negative = inside the loop). */
    public double signedDistanceToCenterLine(double px, double py) {
        double qx = Math.abs(px - CENTER_X) - (HALF_WIDTH - CORNER_RADIUS);
        double qy = Math.abs(py - CENTER_Y) - (HALF_HEIGHT - CORNER_RADIUS);
        double outside = Math.hypot(Math.max(qx, 0), Math.max(qy, 0));
        double inside = Math.min(Math.max(qx, qy), 0);
        return outside + inside - CORNER_RADIUS;
    }

    public double distanceToCenterLine(double px, double py) {
        return Math.abs(signedDistanceToCenterLine(px, py));
    }

    public boolean isOnRoad(double px, double py) {
        return distanceToCenterLine(px, py) <= ROAD_HALF_WIDTH;
    }

    public List<Checkpoint> getCheckpoints() {
        return Collections.unmodifiableList(checkpoints);
    }

    public List<TrackObject> getObjects() {
        return Collections.unmodifiableList(objects);
    }

    public Hitbox getFinishLine() {
        return finishLine;
    }

    public double getStartX(int playerIndex) {
        return startPositions[playerIndex][0];
    }

    public double getStartY(int playerIndex) {
        return startPositions[playerIndex][1];
    }
}
