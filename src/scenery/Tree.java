package scenery;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** A round tree seen from above, with a shadow and a lighter top. */
public class Tree extends SceneryElement {

    private final double x;
    private final double y;
    private final double radius;
    private final boolean pine;

    public Tree(double x, double y, double radius, boolean pine) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.pine = pine;
    }

    @Override
    public void draw(GraphicsContext gc) {
        double r = radius;
        gc.setFill(Color.color(0, 0, 0, 0.25));
        gc.fillOval(x - r + 5, y - r + 6, r * 2, r * 2);

        if (pine) {
            gc.setFill(Color.web("#1b5e20"));
            gc.fillOval(x - r, y - r, r * 2, r * 2);
            gc.setFill(Color.web("#2e7d32"));
            gc.fillOval(x - r * 0.72, y - r * 0.72, r * 1.44, r * 1.44);
            gc.setFill(Color.web("#388e3c"));
            gc.fillOval(x - r * 0.42, y - r * 0.42, r * 0.84, r * 0.84);
            gc.setFill(Color.web("#4caf50"));
            gc.fillOval(x - r * 0.15, y - r * 0.15, r * 0.3, r * 0.3);
        } else {
            gc.setFill(Color.web("#2e6b2a"));
            gc.fillOval(x - r, y - r, r * 2, r * 2);
            gc.setFill(Color.web("#3f8f38"));
            gc.fillOval(x - r * 0.95, y - r * 0.9, r * 1.2, r * 1.2);
            gc.fillOval(x - r * 0.2, y - r * 0.75, r * 1.1, r * 1.1);
            gc.fillOval(x - r * 0.6, y - r * 0.1, r * 1.1, r * 1.0);
            gc.setFill(Color.web("#5fae4f"));
            gc.fillOval(x - r * 0.65, y - r * 0.65, r * 0.7, r * 0.6);
            gc.fillOval(x + r * 0.05, y - r * 0.5, r * 0.55, r * 0.5);
            gc.setFill(Color.web("#8bd46f", 0.7));
            gc.fillOval(x - r * 0.45, y - r * 0.5, r * 0.3, r * 0.25);
        }
    }

    @Override
    public boolean overlaps(double px, double py, double margin) {
        return Math.hypot(px - x, py - y) <= radius + margin;
    }
}
