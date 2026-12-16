package scenery;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;

/** A lake with a natural shoreline, a sandy beach, reeds and lily pads. */
public class Lake extends SceneryElement {

    private static final int POINTS = 64;

    private final double cx;
    private final double cy;
    private final double rx;
    private final double ry;
    private final double seed;

    public Lake(double cx, double cy, double rx, double ry, double seed) {
        this.cx = cx;
        this.cy = cy;
        this.rx = rx;
        this.ry = ry;
        this.seed = seed;
    }

    private double radiusFactor(double angle) {
        return 1 + 0.07 * Math.sin(3 * angle + seed) + 0.04 * Math.sin(5 * angle + 2 * seed)
                + 0.025 * Math.sin(9 * angle + seed * 3);
    }

    private void shapePath(GraphicsContext gc, double scale) {
        gc.beginPath();
        for (int i = 0; i <= POINTS; i++) {
            double a = Math.PI * 2 * i / POINTS;
            double f = radiusFactor(a) * scale;
            double px = cx + Math.cos(a) * rx * f;
            double py = cy + Math.sin(a) * ry * f;
            if (i == 0) {
                gc.moveTo(px, py);
            } else {
                gc.lineTo(px, py);
            }
        }
        gc.closePath();
    }

    @Override
    public void draw(GraphicsContext gc) {
        // darker grass ring, sandy beach and wet sand
        gc.setFill(Color.web("#3f8f3a"));
        shapePath(gc, 1.22);
        gc.fill();
        gc.setFill(Color.web("#e3d199"));
        shapePath(gc, 1.13);
        gc.fill();
        gc.setFill(Color.web("#c2ab72"));
        shapePath(gc, 1.06);
        gc.fill();

        // water: light in the shallow middle highlights, deep blue towards the centre
        RadialGradient water = new RadialGradient(0, 0, cx - rx * 0.2, cy - ry * 0.25,
                Math.max(rx, ry) * 1.1, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#5fb8ee")),
                new Stop(0.55, Color.web("#2a7fc4")),
                new Stop(1, Color.web("#1b5e96")));
        gc.setFill(water);
        shapePath(gc, 1.0);
        gc.fill();

        // shallow edge
        gc.setStroke(Color.web("#9fe0ff", 0.45));
        gc.setLineWidth(4);
        shapePath(gc, 0.97);
        gc.stroke();
        gc.setStroke(Color.web("#ffffff", 0.25));
        gc.setLineWidth(1.5);
        shapePath(gc, 0.92);
        gc.stroke();

        drawLilyPads(gc);
        drawReeds(gc);
    }

    private void drawLilyPads(GraphicsContext gc) {
        double[][] pads = {{0.55, 0.35}, {0.62, 0.15}, {-0.5, 0.45}, {-0.6, 0.3}, {0.2, 0.62}};
        for (int i = 0; i < pads.length; i++) {
            double px = cx + pads[i][0] * rx;
            double py = cy + pads[i][1] * ry;
            double r = 6 + (i % 3) * 2;
            gc.setFill(Color.web("#2e7d32"));
            gc.fillArc(px - r, py - r, r * 2, r * 2, 30 + i * 40, 320,
                    javafx.scene.shape.ArcType.ROUND);
            gc.setFill(Color.web("#66bb6a", 0.8));
            gc.fillOval(px - r * 0.4, py - r * 0.4, r * 0.5, r * 0.5);
            if (i % 2 == 0) {
                gc.setFill(Color.web("#f8bbd0"));
                gc.fillOval(px - 2, py - 2, 4, 4);
            }
        }
    }

    private void drawReeds(GraphicsContext gc) {
        gc.setLineCap(StrokeLineCap.ROUND);
        for (int i = 0; i < 26; i++) {
            double a = Math.PI * 2 * i / 26 + seed;
            if (Math.sin(a * 2 + seed) < 0.1) {
                continue;
            }
            double f = radiusFactor(a) * 1.04;
            double bx = cx + Math.cos(a) * rx * f;
            double by = cy + Math.sin(a) * ry * f;
            for (int k = 0; k < 3; k++) {
                double ox = (k - 1) * 3;
                gc.setStroke(Color.web(k == 1 ? "#33691e" : "#558b2f"));
                gc.setLineWidth(1.6);
                gc.strokeLine(bx + ox, by, bx + ox + (k - 1) * 2, by - 9 - k * 2);
                gc.setFill(Color.web("#6d4c41"));
                gc.fillOval(bx + ox + (k - 1) * 2 - 1.5, by - 12 - k * 2, 3, 5);
            }
        }
    }

    @Override
    public void drawAnimated(GraphicsContext gc, double time) {
        // soft moving sparkles on the water
        for (int i = 0; i < 9; i++) {
            double a = i * 2.1 + seed;
            double d = 0.25 + 0.5 * ((i * 37) % 10) / 10.0;
            double px = cx + Math.cos(a) * rx * d + Math.sin(time * 0.6 + i) * 6;
            double py = cy + Math.sin(a) * ry * d;
            double alpha = 0.15 + 0.25 * (0.5 + 0.5 * Math.sin(time * 2.2 + i * 1.7));
            gc.setStroke(Color.color(1, 1, 1, alpha));
            gc.setLineWidth(1.6);
            gc.strokeArc(px - 9, py - 3, 18, 6, 20, 140, javafx.scene.shape.ArcType.OPEN);
        }
    }

    @Override
    public boolean overlaps(double x, double y, double margin) {
        double ex = (x - cx) / (rx * 1.25 + margin);
        double ey = (y - cy) / (ry * 1.25 + margin);
        return ex * ex + ey * ey <= 1;
    }
}
