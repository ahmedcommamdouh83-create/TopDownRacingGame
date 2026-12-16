package scenery;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

/** A city square with paving, flower beds, benches, trees and a fountain in the middle. */
public class Plaza extends SceneryElement {

    private final double cx;
    private final double cy;
    private final double rx;
    private final double ry;

    public Plaza(double cx, double cy, double rx, double ry) {
        this.cx = cx;
        this.cy = cy;
        this.rx = rx;
        this.ry = ry;
    }

    @Override
    public void draw(GraphicsContext gc) {
        // grass border and paving
        gc.setFill(Color.web("#4e8d3f"));
        gc.fillOval(cx - rx - 10, cy - ry - 10, (rx + 10) * 2, (ry + 10) * 2);
        gc.setFill(Color.web("#d2c3a8"));
        gc.fillOval(cx - rx, cy - ry, rx * 2, ry * 2);

        // paving rings
        gc.setStroke(Color.web("#b5a385"));
        gc.setLineWidth(1);
        for (double f = 0.25; f < 1.0; f += 0.15) {
            gc.strokeOval(cx - rx * f, cy - ry * f, rx * 2 * f, ry * 2 * f);
        }
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * i / 16;
            gc.strokeLine(cx + Math.cos(a) * rx * 0.25, cy + Math.sin(a) * ry * 0.25,
                    cx + Math.cos(a) * rx, cy + Math.sin(a) * ry);
        }
        gc.setStroke(Color.web("#8d7b68"));
        gc.setLineWidth(3);
        gc.strokeOval(cx - rx, cy - ry, rx * 2, ry * 2);

        // flower beds
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 4 + Math.PI / 2 * i;
            double bx = cx + Math.cos(a) * rx * 0.55;
            double by = cy + Math.sin(a) * ry * 0.55;
            gc.setFill(Color.web("#6d4c41"));
            gc.fillOval(bx - 22, by - 11, 44, 22);
            gc.setFill(Color.web("#558b2f"));
            gc.fillOval(bx - 19, by - 9, 38, 18);
            Color[] flowers = {Color.web("#f06292"), Color.web("#ffeb3b"), Color.WHITE, Color.web("#ba68c8")};
            for (int k = 0; k < 7; k++) {
                gc.setFill(flowers[(k + i) % flowers.length]);
                gc.fillOval(bx - 14 + k * 4.5, by - 4 + ((k % 2) * 5), 3.5, 3.5);
            }
        }

        // benches
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 2 * i;
            double bx = cx + Math.cos(a) * rx * 0.5;
            double by = cy + Math.sin(a) * ry * 0.5;
            gc.setFill(Color.web("#5d4037"));
            if (i % 2 == 0) {
                gc.fillRect(bx - 3, by - 10, 6, 20);
            } else {
                gc.fillRect(bx - 12, by - 3, 24, 6);
            }
        }

        // trees around the edge
        for (int i = 0; i < 14; i++) {
            double a = Math.PI * 2 * i / 14 + 0.1;
            double tx = cx + Math.cos(a) * rx * 0.86;
            double ty = cy + Math.sin(a) * ry * 0.82;
            new Tree(tx, ty, 9, i % 3 == 0).draw(gc);
        }

        // fountain basin
        double r = 34;
        gc.setFill(Color.color(0, 0, 0, 0.25));
        gc.fillOval(cx - r + 3, cy - r + 4, r * 2, r * 2);
        gc.setFill(Color.web("#bdbdbd"));
        gc.fillOval(cx - r, cy - r, r * 2, r * 2);
        gc.setFill(new RadialGradient(0, 0, cx, cy, r, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#81d4fa")), new Stop(1, Color.web("#0277bd"))));
        gc.fillOval(cx - r + 5, cy - r + 5, (r - 5) * 2, (r - 5) * 2);
        gc.setFill(Color.web("#e0e0e0"));
        gc.fillOval(cx - 8, cy - 8, 16, 16);
        gc.setFill(Color.web("#9e9e9e"));
        gc.fillOval(cx - 4, cy - 4, 8, 8);
    }

    @Override
    public void drawAnimated(GraphicsContext gc, double time) {
        // ripples moving out from the centre of the fountain
        for (int i = 0; i < 3; i++) {
            double phase = (time * 0.6 + i / 3.0) % 1.0;
            double r = 10 + phase * 18;
            gc.setStroke(Color.color(1, 1, 1, 0.5 * (1 - phase)));
            gc.setLineWidth(1.5);
            gc.strokeOval(cx - r, cy - r, r * 2, r * 2);
        }
        // water spray
        for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * i / 12 + time * 0.8;
            double d = 6 + 5 * (0.5 + 0.5 * Math.sin(time * 6 + i));
            gc.setFill(Color.color(0.85, 0.95, 1, 0.8));
            gc.fillOval(cx + Math.cos(a) * d - 1.5, cy + Math.sin(a) * d - 1.5, 3, 3);
        }
    }

    @Override
    public boolean overlaps(double x, double y, double margin) {
        double ex = (x - cx) / (rx + 12 + margin);
        double ey = (y - cy) / (ry + 12 + margin);
        return ex * ex + ey * ey <= 1;
    }
}
