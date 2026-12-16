package scenery;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** A decorative stone on the grass (not an obstacle). */
public class DecorRock extends SceneryElement {

    private final double x;
    private final double y;
    private final double radius;
    private final double seed;

    public DecorRock(double x, double y, double radius, double seed) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.seed = seed;
    }

    private void shape(GraphicsContext gc, double ox, double oy, double scale) {
        gc.beginPath();
        int n = 9;
        for (int i = 0; i <= n; i++) {
            double a = Math.PI * 2 * i / n;
            double r = radius * scale * (0.78 + 0.22 * Math.sin(a * 3 + seed));
            double px = x + ox + Math.cos(a) * r;
            double py = y + oy + Math.sin(a) * r * 0.8;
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
        gc.setFill(Color.color(0, 0, 0, 0.25));
        shape(gc, 3, 4, 1.0);
        gc.fill();
        gc.setFill(Color.web("#7d7d7d"));
        shape(gc, 0, 0, 1.0);
        gc.fill();
        gc.setFill(Color.web("#a3a3a3"));
        shape(gc, -radius * 0.2, -radius * 0.2, 0.55);
        gc.fill();
        gc.setStroke(Color.web("#5a5a5a"));
        gc.setLineWidth(1);
        shape(gc, 0, 0, 1.0);
        gc.stroke();
    }

    @Override
    public boolean overlaps(double px, double py, double margin) {
        return Math.hypot(px - x, py - y) <= radius + margin;
    }
}
