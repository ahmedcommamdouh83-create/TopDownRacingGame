package scenery;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** A small bush, sometimes with flowers. */
public class Bush extends SceneryElement {

    private final double x;
    private final double y;
    private final double radius;
    private final Color flowerColor;

    public Bush(double x, double y, double radius, Color flowerColor) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.flowerColor = flowerColor;
    }

    @Override
    public void draw(GraphicsContext gc) {
        double r = radius;
        gc.setFill(Color.color(0, 0, 0, 0.2));
        gc.fillOval(x - r + 3, y - r * 0.6 + 4, r * 2.2, r * 1.6);
        gc.setFill(Color.web("#33802f"));
        gc.fillOval(x - r, y - r * 0.7, r * 1.3, r * 1.3);
        gc.fillOval(x - r * 0.1, y - r * 0.8, r * 1.2, r * 1.2);
        gc.fillOval(x - r * 0.5, y - r * 0.2, r * 1.3, r * 1.1);
        gc.setFill(Color.web("#4fa046"));
        gc.fillOval(x - r * 0.7, y - r * 0.5, r * 0.6, r * 0.5);
        gc.fillOval(x + r * 0.1, y - r * 0.55, r * 0.5, r * 0.45);
        if (flowerColor != null) {
            gc.setFill(flowerColor);
            gc.fillOval(x - r * 0.4, y - r * 0.1, 4, 4);
            gc.fillOval(x + r * 0.35, y - r * 0.3, 4, 4);
            gc.fillOval(x + r * 0.05, y + r * 0.35, 4, 4);
        }
    }

    @Override
    public boolean overlaps(double px, double py, double margin) {
        return Math.hypot(px - x, py - y) <= radius + margin;
    }
}
