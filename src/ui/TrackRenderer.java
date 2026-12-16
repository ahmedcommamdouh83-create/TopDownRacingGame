package ui;

import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;
import scenery.River;
import scenery.Scenery;
import track.Checkpoint;
import track.Hitbox;
import track.Track;

/** Draws everything that does not move: grass, water, road, bridges and decorations. */
public final class TrackRenderer {

    private TrackRenderer() {
    }

    public static void drawBackground(GraphicsContext gc, Track track, Scenery scenery) {
        drawCityGround(gc);
        scenery.drawWater(gc);
        drawSidewalks(gc);
        drawRoad(gc, track);
        drawWalls(gc);
        drawBridges(gc, scenery.getRiver());
        drawStartFinish(gc, track);
        scenery.drawDecorations(gc);
        drawBorderFence(gc);
    }

    /** Concrete city ground with paving joints and stains. */
    private static void drawCityGround(GraphicsContext gc) {
        gc.setFill(Color.web("#7d8287"));
        gc.fillRect(0, 0, Track.WIDTH, Track.HEIGHT);
        gc.setStroke(Color.color(0, 0, 0, 0.08));
        gc.setLineWidth(1);
        for (double x = 0; x < Track.WIDTH; x += 24) {
            gc.strokeLine(x, 0, x, Track.HEIGHT);
        }
        for (double y = 0; y < Track.HEIGHT; y += 24) {
            gc.strokeLine(0, y, Track.WIDTH, y);
        }
        Random random = new Random(5);
        for (int i = 0; i < 160; i++) {
            double x = random.nextDouble() * Track.WIDTH;
            double y = random.nextDouble() * Track.HEIGHT;
            double r = 3 + random.nextDouble() * 10;
            gc.setFill(random.nextBoolean() ? Color.color(0, 0, 0, 0.06) : Color.color(1, 1, 1, 0.05));
            gc.fillOval(x, y, r * 1.6, r);
        }
    }

    /** Light grey sidewalks on both sides of the road. */
    private static void drawSidewalks(GraphicsContext gc) {
        double offset = Track.ROAD_HALF_WIDTH + 26;
        gc.setLineCap(StrokeLineCap.BUTT);
        for (double side : new double[]{offset, -offset}) {
            gc.setStroke(Color.web("#5f6469"));
            strokeLoop(gc, side, 26);
            gc.setStroke(Color.web("#b9bec3"));
            strokeLoop(gc, side, 22);
            gc.setStroke(Color.color(0, 0, 0, 0.15));
            gc.setLineDashes(1.5, 16);
            strokeLoop(gc, side, 22);
            gc.setLineDashes((double[]) null);
        }
    }

    private static void strokeLoop(GraphicsContext gc, double offset, double lineWidth) {
        double hw = Track.HALF_WIDTH + offset;
        double hh = Track.HALF_HEIGHT + offset;
        double r = Track.CORNER_RADIUS + offset;
        gc.setLineWidth(lineWidth);
        gc.strokeRoundRect(Track.CENTER_X - hw, Track.CENTER_Y - hh, hw * 2, hh * 2, r * 2, r * 2);
    }

    private static void drawRoad(GraphicsContext gc, Track track) {
        double road = Track.ROAD_HALF_WIDTH * 2;
        gc.setLineCap(StrokeLineCap.BUTT);

        // soft shadow / verge
        gc.setStroke(Color.color(0, 0, 0, 0.18));
        strokeLoop(gc, 0, road + 26);

        // red and white kerbs on both edges
        gc.setStroke(Color.WHITE);
        strokeLoop(gc, 0, road + 14);
        gc.setStroke(Color.web("#d32f2f"));
        gc.setLineDashes(18, 18);
        strokeLoop(gc, Track.ROAD_HALF_WIDTH + 3.5, 7);
        strokeLoop(gc, -Track.ROAD_HALF_WIDTH - 3.5, 7);
        gc.setLineDashes((double[]) null);

        // asphalt
        gc.setStroke(Color.web("#4b4f54"));
        strokeLoop(gc, 0, road);
        gc.setStroke(Color.web("#565b61"));
        strokeLoop(gc, 0, road * 0.55);

        // asphalt texture
        Random random = new Random(11);
        for (int i = 0; i < 1800; i++) {
            double x = random.nextDouble() * Track.WIDTH;
            double y = random.nextDouble() * Track.HEIGHT;
            if (track.distanceToCenterLine(x, y) < Track.ROAD_HALF_WIDTH - 2) {
                gc.setFill(random.nextBoolean() ? Color.color(0, 0, 0, 0.18) : Color.color(1, 1, 1, 0.07));
                gc.fillRect(x, y, 1.5, 1.5);
            }
        }

        // white edge lines and dashed centre line
        gc.setStroke(Color.color(1, 1, 1, 0.85));
        strokeLoop(gc, Track.ROAD_HALF_WIDTH - 5, 2);
        strokeLoop(gc, -Track.ROAD_HALF_WIDTH + 5, 2);
        gc.setStroke(Color.color(1, 1, 1, 0.55));
        gc.setLineDashes(22, 20);
        strokeLoop(gc, 0, 3);
        gc.setLineDashes((double[]) null);
    }

    /** Metal guard rails on both sides of the road: the cars cannot leave the track. */
    private static void drawWalls(GraphicsContext gc) {
        double offset = Track.ROAD_HALF_WIDTH + 12;
        for (double side : new double[]{offset, -offset}) {
            gc.setStroke(Color.color(0, 0, 0, 0.3));
            strokeLoop(gc, side + 2, 6);
            gc.setStroke(Color.web("#90a4ae"));
            strokeLoop(gc, side, 5);
            gc.setStroke(Color.web("#eceff1"));
            strokeLoop(gc, side - 1, 1.5);
            gc.setStroke(Color.web("#455a64"));
            gc.setLineDashes(3, 21);
            strokeLoop(gc, side, 7);
            gc.setLineDashes((double[]) null);
        }
    }

    private static void drawBridges(GraphicsContext gc, River river) {
        double topY = Track.CENTER_Y - Track.HALF_HEIGHT;
        double bottomY = Track.CENTER_Y + Track.HALF_HEIGHT;
        drawBridge(gc, river.xAt(topY), topY, river.getWidth());
        drawBridge(gc, river.xAt(bottomY), bottomY, river.getWidth());
    }

    private static void drawBridge(GraphicsContext gc, double x, double centerY, double riverWidth) {
        double half = riverWidth / 2 + 14;
        double top = centerY - Track.ROAD_HALF_WIDTH - 9;
        double bottom = centerY + Track.ROAD_HALF_WIDTH + 9;
        // shadow on the water
        gc.setFill(Color.color(0, 0, 0, 0.25));
        gc.fillRect(x - half, bottom, half * 2, 6);
        // stone railings
        for (double ry : new double[]{top - 4, bottom - 4}) {
            gc.setFill(Color.web("#8d8173"));
            gc.fillRoundRect(x - half, ry, half * 2, 8, 4, 4);
            gc.setFill(Color.web("#b5a998"));
            gc.fillRect(x - half + 2, ry + 1, half * 2 - 4, 3);
            gc.setFill(Color.web("#6d6255"));
            for (double px = x - half; px <= x + half; px += 12) {
                gc.fillRect(px, ry - 1, 4, 10);
            }
        }
    }

    private static void drawStartFinish(GraphicsContext gc, Track track) {
        Hitbox line = track.getFinishLine();
        double cell = 10;
        int rows = (int) Math.round(line.getHeight() / cell);
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < 2; col++) {
                gc.setFill((row + col) % 2 == 0 ? Color.WHITE : Color.web("#111111"));
                gc.fillRect(line.getX() + col * cell, line.getY() + row * cell, cell, cell);
            }
        }
        // starting boxes
        gc.setStroke(Color.color(1, 1, 1, 0.8));
        gc.setLineWidth(2);
        for (int i = 0; i < 2; i++) {
            double sx = track.getStartX(i);
            double sy = track.getStartY(i);
            gc.strokeLine(sx + 24, sy - 16, sx + 24, sy + 16);
            gc.strokeLine(sx - 20, sy - 16, sx + 24, sy - 16);
            gc.strokeLine(sx - 20, sy + 16, sx + 24, sy + 16);
        }
        gc.setFill(Color.color(1, 1, 1, 0.9));
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 11));
        gc.fillText("START / FINISH", 560, line.getY() + line.getHeight() + 22);
    }

    private static void drawBorderFence(GraphicsContext gc) {
        gc.setStroke(Color.web("#5d4037"));
        gc.setLineWidth(6);
        gc.strokeRect(3, 3, Track.WIDTH - 6, Track.HEIGHT - 6);
        gc.setStroke(Color.web("#a1887f"));
        gc.setLineWidth(2);
        gc.strokeRect(3, 3, Track.WIDTH - 6, Track.HEIGHT - 6);
    }

    /** Debug mode (F3): shows the invisible checkpoints and the finish area. */
    public static void drawDebug(GraphicsContext gc, Track track) {
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 14));
        for (Checkpoint cp : track.getCheckpoints()) {
            Hitbox a = cp.getArea();
            gc.setFill(Color.color(1, 1, 0, 0.35));
            gc.fillRect(a.getX(), a.getY(), a.getWidth(), a.getHeight());
            gc.setFill(Color.BLACK);
            gc.fillText("CP" + (cp.getIndex() + 1), a.getX() + 4, a.getY() + 16);
        }
        Hitbox f = track.getFinishLine();
        gc.setFill(Color.color(1, 0, 1, 0.35));
        gc.fillRect(f.getX(), f.getY(), f.getWidth(), f.getHeight());
    }
}
