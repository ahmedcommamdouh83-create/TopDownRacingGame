package scenery;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/** A winding river with sandy banks and water flowing downstream. */
public class River extends SceneryElement {

    private final double[][] points;
    private final double width;
    private final boolean urban;
    private final List<double[]> samples = new ArrayList<>();

    public River(double[][] points, double width) {
        this(points, width, false);
    }

    /** urban = true draws a city canal with concrete walls instead of sandy banks. */
    public River(double[][] points, double width, boolean urban) {
        this.points = points;
        this.width = width;
        this.urban = urban;
        buildSamples();
    }

    /** Samples along the smooth curve, used for ripples and for overlap tests. */
    private void buildSamples() {
        double startX = points[0][0];
        double startY = points[0][1];
        for (int i = 1; i < points.length - 1; i++) {
            double ctrlX = points[i][0];
            double ctrlY = points[i][1];
            double endX = (points[i][0] + points[i + 1][0]) / 2;
            double endY = (points[i][1] + points[i + 1][1]) / 2;
            if (i == points.length - 2) {
                endX = points[i + 1][0];
                endY = points[i + 1][1];
            }
            for (int s = 0; s < 20; s++) {
                double t = s / 20.0;
                double u = 1 - t;
                double x = u * u * startX + 2 * u * t * ctrlX + t * t * endX;
                double y = u * u * startY + 2 * u * t * ctrlY + t * t * endY;
                samples.add(new double[]{x, y});
            }
            startX = endX;
            startY = endY;
        }
        samples.add(new double[]{startX, startY});
    }

    private void path(GraphicsContext gc) {
        gc.beginPath();
        gc.moveTo(points[0][0], points[0][1]);
        for (int i = 1; i < points.length - 1; i++) {
            double endX = (points[i][0] + points[i + 1][0]) / 2;
            double endY = (points[i][1] + points[i + 1][1]) / 2;
            if (i == points.length - 2) {
                endX = points[i + 1][0];
                endY = points[i + 1][1];
            }
            gc.quadraticCurveTo(points[i][0], points[i][1], endX, endY);
        }
    }

    private void strokePath(GraphicsContext gc, Color color, double lineWidth) {
        gc.setStroke(color);
        gc.setLineWidth(lineWidth);
        path(gc);
        gc.stroke();
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        if (urban) {
            drawCanal(gc);
            return;
        }
        strokePath(gc, Color.web("#3f8f3a"), width + 30);     // darker grass along the banks
        strokePath(gc, Color.web("#e0cc90"), width + 20);     // sand
        strokePath(gc, Color.web("#a88f5a"), width + 8);      // wet mud
        strokePath(gc, Color.web("#1f6aa8"), width);          // deep water
        strokePath(gc, Color.web("#3d93d6"), width * 0.65);   // lighter middle
        strokePath(gc, Color.web("#8fd6ff", 0.35), width * 0.18);

        // small stones on the banks
        for (int i = 5; i < samples.size(); i += 11) {
            double[] p = samples.get(i);
            double side = (i % 2 == 0) ? 1 : -1;
            double sx = p[0] + side * (width / 2 + 6);
            gc.setFill(Color.web("#8d8d8d"));
            gc.fillOval(sx - 3, p[1] - 2, 6, 4);
            gc.setFill(Color.web("#bdbdbd"));
            gc.fillOval(sx - 2, p[1] - 2, 3, 2);
        }
    }

    private void drawCanal(GraphicsContext gc) {
        gc.setLineCap(StrokeLineCap.BUTT);
        strokePath(gc, Color.web("#5d6266"), width + 26);     // pavement edge
        strokePath(gc, Color.web("#a8adb2"), width + 20);     // concrete wall top
        strokePath(gc, Color.web("#6b7176"), width + 8);      // wall face
        strokePath(gc, Color.web("#1d5a78"), width);          // water
        strokePath(gc, Color.web("#2f7799"), width * 0.65);
        strokePath(gc, Color.web("#8fd6ff", 0.25), width * 0.15);
        // railing posts on both sides
        for (int i = 3; i < samples.size(); i += 6) {
            double[] p = samples.get(i);
            gc.setFill(Color.web("#37474f"));
            gc.fillRect(p[0] - width / 2 - 11, p[1] - 1.5, 3, 3);
            gc.fillRect(p[0] + width / 2 + 8, p[1] - 1.5, 3, 3);
        }
        gc.setLineCap(StrokeLineCap.ROUND);
    }

    @Override
    public void drawAnimated(GraphicsContext gc, double time) {
        int n = samples.size();
        int shift = (int) (time * 18);
        gc.setLineCap(StrokeLineCap.ROUND);
        for (int i = 0; i < n - 3; i += 9) {
            int index = (i + shift) % (n - 3);
            double[] a = samples.get(index);
            double[] b = samples.get(index + 2);
            double offset = ((i / 9) % 3 - 1) * width * 0.22;
            gc.setStroke(Color.color(1, 1, 1, 0.35));
            gc.setLineWidth(1.8);
            gc.strokeLine(a[0] + offset, a[1], b[0] + offset, b[1]);
        }
    }

    /** The point of the river closest to a given y (used to place bridges). */
    public double xAt(double y) {
        double best = samples.get(0)[0];
        double bestDist = Double.MAX_VALUE;
        for (double[] p : samples) {
            double d = Math.abs(p[1] - y);
            if (d < bestDist) {
                bestDist = d;
                best = p[0];
            }
        }
        return best;
    }

    public double getWidth() {
        return width;
    }

    @Override
    public boolean overlaps(double x, double y, double margin) {
        double limit = width / 2 + 16 + margin;
        for (double[] p : samples) {
            if (Math.hypot(p[0] - x, p[1] - y) <= limit) {
                return true;
            }
        }
        return false;
    }
}
