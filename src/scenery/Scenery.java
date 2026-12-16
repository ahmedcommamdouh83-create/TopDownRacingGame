package scenery;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import track.Track;

/** Builds and holds all the decorations around the track. */
public class Scenery {

    private final List<SceneryElement> water = new ArrayList<>();
    private final List<SceneryElement> decorations = new ArrayList<>();
    private final River river;

    public Scenery(Track track) {
        river = new River(new double[][]{
            {345, -30}, {350, 50}, {356, 140}, {384, 205},
            {400, 245}, {398, 290}, {380, 380}, {362, 470}, {370, 560}, {366, 690}
        }, 40);
        water.add(river);
        water.add(new Lake(705, 330, 185, 92, 1.3));
        water.add(new Lake(400, 245, 68, 44, 4.1));

        Random random = new Random(7);
        placeDecorations(track, random);
    }

    private void placeDecorations(Track track, Random random) {
        Color[] flowers = {Color.web("#ffeb3b"), Color.web("#f06292"), Color.web("#ffffff"), null, null};
        int trees = 0;
        int bushes = 0;
        int rocks = 0;
        int attempts = 0;
        while ((trees < 55 || bushes < 40 || rocks < 18) && attempts < 6000) {
            attempts++;
            double x = 8 + random.nextDouble() * (Track.WIDTH - 16);
            double y = 8 + random.nextDouble() * (Track.HEIGHT - 16);
            int kind = random.nextInt(3);
            double r;
            if (kind == 0 && trees < 55) {
                r = 13 + random.nextDouble() * 10;
            } else if (kind == 1 && bushes < 40) {
                r = 7 + random.nextDouble() * 5;
            } else if (kind == 2 && rocks < 18) {
                r = 5 + random.nextDouble() * 6;
            } else {
                continue;
            }
            if (!isFree(track, x, y, r)) {
                continue;
            }
            if (kind == 0) {
                decorations.add(new Tree(x, y, r, random.nextInt(3) == 0));
                trees++;
            } else if (kind == 1) {
                decorations.add(new Bush(x, y, r, flowers[random.nextInt(flowers.length)]));
                bushes++;
            } else {
                decorations.add(new DecorRock(x, y, r, random.nextDouble() * 10));
                rocks++;
            }
        }
        // draw small things first and trees last so trees look taller
        decorations.sort((a, b) -> Integer.compare(order(a), order(b)));
    }

    private static int order(SceneryElement e) {
        if (e instanceof DecorRock) {
            return 0;
        }
        if (e instanceof Bush) {
            return 1;
        }
        return 2;
    }

    private boolean isFree(Track track, double x, double y, double r) {
        if (track.distanceToCenterLine(x, y) < Track.ROAD_HALF_WIDTH + r + 14) {
            return false;
        }
        for (SceneryElement w : water) {
            if (w.overlaps(x, y, r + 2)) {
                return false;
            }
        }
        for (SceneryElement d : decorations) {
            if (d.overlaps(x, y, r - 3)) {
                return false;
            }
        }
        return true;
    }

    public void drawWater(GraphicsContext gc) {
        for (SceneryElement w : water) {
            w.draw(gc);
        }
    }

    public void drawDecorations(GraphicsContext gc) {
        for (SceneryElement d : decorations) {
            d.draw(gc);
        }
    }

    public void drawAnimated(GraphicsContext gc, double time) {
        for (SceneryElement w : water) {
            w.drawAnimated(gc, time);
        }
    }

    public River getRiver() {
        return river;
    }
}
