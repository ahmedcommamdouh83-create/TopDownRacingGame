package scenery;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import track.Track;

/** Builds and holds the city around the track: canal, park, square, buildings, lamps and trees. */
public class Scenery {

    private static final double SIDEWALK_EDGE = Track.ROAD_HALF_WIDTH + 40;

    private final List<SceneryElement> water = new ArrayList<>();
    private final List<SceneryElement> ground = new ArrayList<>();
    private final List<Building> buildings = new ArrayList<>();
    private final List<SceneryElement> greenery = new ArrayList<>();
    private final List<StreetLamp> lamps = new ArrayList<>();
    private final River river;

    public Scenery(Track track) {
        river = new River(new double[][]{
            {345, -30}, {350, 50}, {356, 140}, {384, 205},
            {400, 245}, {398, 290}, {380, 380}, {362, 470}, {370, 560}, {366, 690}
        }, 40, true);
        water.add(river);
        water.add(new Lake(400, 245, 68, 44, 4.1));          // small city park pond
        ground.add(new Plaza(705, 330, 175, 88));             // city square with a fountain

        Random random = new Random(21);
        placeBuildings(track, random);
        placeLamps();
        placeGreenery(track, random);
    }

    private void placeBuildings(Track track, Random random) {
        int attempts = 0;
        while (buildings.size() < 110 && attempts < 40000) {
            attempts++;
            // try big buildings first, then smaller ones to fill the gaps
            double scale = attempts < 15000 ? 1.0 : 0.6;
            double w = (26 + random.nextInt(9) * 10) * scale + 14;
            double h = (26 + random.nextInt(8) * 10) * scale + 14;
            double x = 4 + random.nextDouble() * (Track.WIDTH - w - 8);
            double y = 4 + random.nextDouble() * (Track.HEIGHT - h - 8);
            if (isRectFree(track, x, y, w, h)) {
                buildings.add(new Building(x, y, w, h, random));
            }
        }
    }

    private boolean isRectFree(Track track, double x, double y, double w, double h) {
        for (int i = 0; i <= 4; i++) {
            for (int j = 0; j <= 4; j++) {
                double px = x + w * i / 4.0;
                double py = y + h * j / 4.0;
                if (track.distanceToCenterLine(px, py) < SIDEWALK_EDGE + 4) {
                    return false;
                }
                if (blockedByWaterOrSquare(px, py, 6)) {
                    return false;
                }
            }
        }
        for (Building b : buildings) {
            if (b.intersects(x, y, w, h, 6)) {
                return false;
            }
        }
        return true;
    }

    private boolean blockedByWaterOrSquare(double x, double y, double margin) {
        for (SceneryElement w : water) {
            if (w.overlaps(x, y, margin)) {
                return true;
            }
        }
        for (SceneryElement g : ground) {
            if (g.overlaps(x, y, margin)) {
                return true;
            }
        }
        return false;
    }

    /** Lamps along both sidewalks, one every 80 pixels. */
    private void placeLamps() {
        double offset = Track.ROAD_HALF_WIDTH + 30;
        for (double side : new double[]{offset, -offset}) {
            for (double[] p : loopPoints(side, 80)) {
                if (!river.overlaps(p[0], p[1], 2)) {
                    lamps.add(new StreetLamp(p[0], p[1]));
                }
            }
        }
    }

    /** Small trees and bushes in the gaps between buildings. */
    private void placeGreenery(Track track, Random random) {
        Color[] flowers = {Color.web("#ffeb3b"), Color.web("#f06292"), null};
        int placed = 0;
        int attempts = 0;
        while (placed < 45 && attempts < 8000) {
            attempts++;
            double x = 8 + random.nextDouble() * (Track.WIDTH - 16);
            double y = 8 + random.nextDouble() * (Track.HEIGHT - 16);
            boolean tree = random.nextInt(3) > 0;
            double r = tree ? 8 + random.nextDouble() * 5 : 6 + random.nextDouble() * 3;
            if (track.distanceToCenterLine(x, y) < SIDEWALK_EDGE + r) {
                continue;
            }
            if (blockedByWaterOrSquare(x, y, r + 2)) {
                continue;
            }
            boolean free = true;
            for (Building b : buildings) {
                if (b.overlaps(x, y, r + 3)) {
                    free = false;
                    break;
                }
            }
            for (SceneryElement g : greenery) {
                if (g.overlaps(x, y, r - 2)) {
                    free = false;
                    break;
                }
            }
            if (!free) {
                continue;
            }
            if (tree) {
                greenery.add(new Tree(x, y, r, random.nextInt(3) == 0));
            } else {
                greenery.add(new Bush(x, y, r, flowers[random.nextInt(flowers.length)]));
            }
            placed++;
        }
    }

    /** Points along a loop parallel to the road centre line (offset > 0 = outside). */
    private static List<double[]> loopPoints(double offset, double spacing) {
        double a = Track.HALF_WIDTH - Track.CORNER_RADIUS;
        double b = Track.HALF_HEIGHT - Track.CORNER_RADIUS;
        double r = Track.CORNER_RADIUS + offset;
        double cx = Track.CENTER_X;
        double cy = Track.CENTER_Y;
        List<double[]> points = new ArrayList<>();
        for (double x = cx - a; x <= cx + a; x += spacing) {
            points.add(new double[]{x, cy - b - r});
            points.add(new double[]{x, cy + b + r});
        }
        for (double y = cy - b + spacing / 2; y < cy + b; y += spacing) {
            points.add(new double[]{cx - a - r, y});
            points.add(new double[]{cx + a + r, y});
        }
        double[][] corners = {{cx + a, cy - b, -90}, {cx + a, cy + b, 0}, {cx - a, cy + b, 90}, {cx - a, cy - b, 180}};
        double step = Math.toDegrees(spacing / r);
        for (double[] c : corners) {
            for (double angle = c[2] + step; angle < c[2] + 90 - step / 2; angle += step) {
                double rad = Math.toRadians(angle);
                points.add(new double[]{c[0] + Math.cos(rad) * r, c[1] + Math.sin(rad) * r});
            }
        }
        return points;
    }

    public void drawWater(GraphicsContext gc) {
        for (SceneryElement w : water) {
            w.draw(gc);
        }
        for (SceneryElement g : ground) {
            g.draw(gc);
        }
    }

    public void drawDecorations(GraphicsContext gc) {
        for (SceneryElement g : greenery) {
            g.draw(gc);
        }
        for (Building b : buildings) {
            b.draw(gc);
        }
        for (StreetLamp lamp : lamps) {
            lamp.draw(gc);
        }
    }

    public void drawAnimated(GraphicsContext gc, double time) {
        for (SceneryElement w : water) {
            w.drawAnimated(gc, time);
        }
        for (SceneryElement g : ground) {
            g.drawAnimated(gc, time);
        }
        for (StreetLamp lamp : lamps) {
            lamp.drawAnimated(gc, time);
        }
    }

    public River getRiver() {
        return river;
    }
}
