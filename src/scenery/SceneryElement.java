package scenery;

import javafx.scene.canvas.GraphicsContext;

/** Decoration around the track (lakes, river, trees...). It never affects the race rules. */
public abstract class SceneryElement {

    /** Draws the element once on the static background. */
    public abstract void draw(GraphicsContext gc);

    /** Draws moving details (water ripples, sparkles). Most elements have none. */
    public void drawAnimated(GraphicsContext gc, double time) {
    }

    /** True if a point (plus a margin) touches this element. Used to place decorations. */
    public abstract boolean overlaps(double x, double y, double margin);
}
