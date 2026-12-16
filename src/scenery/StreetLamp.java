package scenery;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** A street lamp on the sidewalk, with a warm glow that flickers a little. */
public class StreetLamp extends SceneryElement {

    private final double x;
    private final double y;

    public StreetLamp(double x, double y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setFill(Color.color(0, 0, 0, 0.3));
        gc.fillOval(x - 1, y + 1, 6, 6);
        gc.setFill(Color.web("#37474f"));
        gc.fillOval(x - 3, y - 3, 6, 6);
        gc.setFill(Color.web("#fff59d"));
        gc.fillOval(x - 1.8, y - 1.8, 3.6, 3.6);
    }

    @Override
    public void drawAnimated(GraphicsContext gc, double time) {
        double pulse = 0.14 + 0.04 * Math.sin(time * 3 + x * 0.1);
        gc.setFill(Color.color(1, 0.93, 0.55, pulse));
        gc.fillOval(x - 12, y - 12, 24, 24);
    }

    @Override
    public boolean overlaps(double px, double py, double margin) {
        return Math.hypot(px - x, py - y) <= 4 + margin;
    }
}
