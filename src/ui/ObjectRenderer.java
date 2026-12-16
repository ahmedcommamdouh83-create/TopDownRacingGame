package ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import track.TrackObject;

/** Draws cones, barrels, rocks, boost pads, oil spills and bonus stars. */
public final class ObjectRenderer {

    private ObjectRenderer() {
    }

    public static void draw(GraphicsContext gc, TrackObject o, double time) {
        if (!o.isActive()) {
            return;
        }
        double x = o.getX();
        double y = o.getY();
        double s = o.getSize();
        switch (o.getKind()) {
            case CONE:
                drawCone(gc, x, y, s);
                break;
            case BARREL:
                drawBarrel(gc, x, y, s);
                break;
            case ROCK:
                drawRock(gc, x, y, s);
                break;
            case BOOST:
                drawBoost(gc, x, y, s, time);
                break;
            case OIL:
                drawOil(gc, x, y, s, time);
                break;
            case BONUS:
                drawStar(gc, x, y, s, time);
                break;
            default:
                break;
        }
    }

    private static void drawCone(GraphicsContext gc, double x, double y, double s) {
        double r = s / 2;
        gc.setFill(Color.color(0, 0, 0, 0.3));
        gc.fillOval(x - r + 2, y - r + 3, s, s);
        gc.setFill(Color.web("#e65100"));
        gc.fillRect(x - r, y - r, s, s);                          // square base
        gc.setFill(Color.web("#ff6d00"));
        gc.fillOval(x - r * 0.8, y - r * 0.8, s * 0.8, s * 0.8);
        gc.setFill(Color.WHITE);
        gc.fillOval(x - r * 0.5, y - r * 0.5, s * 0.5, s * 0.5);  // white stripe
        gc.setFill(Color.web("#ff9100"));
        gc.fillOval(x - r * 0.28, y - r * 0.28, s * 0.28, s * 0.28);
    }

    private static void drawBarrel(GraphicsContext gc, double x, double y, double s) {
        double r = s / 2;
        gc.setFill(Color.color(0, 0, 0, 0.3));
        gc.fillOval(x - r + 3, y - r + 4, s, s);
        gc.setFill(Color.web("#b71c1c"));
        gc.fillOval(x - r, y - r, s, s);
        gc.setStroke(Color.web("#3e2723"));
        gc.setLineWidth(2);
        gc.strokeOval(x - r, y - r, s, s);
        gc.strokeOval(x - r * 0.65, y - r * 0.65, s * 0.65, s * 0.65);
        gc.setFill(Color.web("#e53935"));
        gc.fillOval(x - r * 0.45, y - r * 0.45, s * 0.45, s * 0.45);
        gc.setFill(Color.web("#ffeb3b"));
        gc.fillOval(x - 2, y - 2, 4, 4);
    }

    private static void drawRock(GraphicsContext gc, double x, double y, double s) {
        double r = s / 2;
        double[] xs = new double[8];
        double[] ys = new double[8];
        double[] sh = new double[8];
        double[] shy = new double[8];
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8;
            double rr = r * (0.8 + 0.2 * Math.sin(i * 2.3 + x));
            xs[i] = x + Math.cos(a) * rr;
            ys[i] = y + Math.sin(a) * rr;
            sh[i] = xs[i] + 3;
            shy[i] = ys[i] + 4;
        }
        gc.setFill(Color.color(0, 0, 0, 0.35));
        gc.fillPolygon(sh, shy, 8);
        gc.setFill(Color.web("#6d6d6d"));
        gc.fillPolygon(xs, ys, 8);
        gc.setFill(Color.web("#9e9e9e"));
        gc.fillOval(x - r * 0.55, y - r * 0.6, r * 0.9, r * 0.7);
        gc.setFill(Color.web("#c7c7c7"));
        gc.fillOval(x - r * 0.4, y - r * 0.5, r * 0.35, r * 0.25);
        gc.setStroke(Color.web("#424242"));
        gc.setLineWidth(1.2);
        gc.strokePolygon(xs, ys, 8);
    }

    private static void drawBoost(GraphicsContext gc, double x, double y, double s, double time) {
        double r = s / 2;
        double pulse = 0.5 + 0.5 * Math.sin(time * 6);
        gc.setFill(Color.color(0, 0.9, 1, 0.18 + 0.2 * pulse));
        gc.fillRoundRect(x - r - 5, y - r - 5, s + 10, s + 10, 14, 14);
        gc.setFill(Color.web("#006064"));
        gc.fillRoundRect(x - r, y - r, s, s, 10, 10);
        gc.setStroke(Color.web("#18ffff"));
        gc.setLineWidth(2);
        gc.strokeRoundRect(x - r, y - r, s, s, 10, 10);
        // lightning bolt
        gc.setFill(Color.color(1, 1, 0.3, 0.7 + 0.3 * pulse));
        gc.fillPolygon(new double[]{x + 2, x - 7, x - 1, x - 4, x + 7, x + 1},
                new double[]{y - 12, y + 2, y + 2, y + 12, y - 3, y - 3}, 6);
    }

    private static void drawOil(GraphicsContext gc, double x, double y, double s, double time) {
        double r = s / 2;
        gc.setFill(Color.web("#111111", 0.9));
        gc.fillOval(x - r, y - r * 0.75, s, s * 0.75);
        gc.fillOval(x - r * 0.8, y - r * 0.2, s * 0.55, s * 0.55);
        gc.fillOval(x + r * 0.05, y - r * 0.9, s * 0.5, s * 0.45);
        // rainbow sheen
        double shift = Math.sin(time * 2) * 2;
        gc.setStroke(Color.web("#7e57c2", 0.6));
        gc.setLineWidth(1.5);
        gc.strokeArc(x - r * 0.6 + shift, y - r * 0.5, s * 0.6, s * 0.35, 10, 160, ArcType.OPEN);
        gc.setStroke(Color.web("#26c6da", 0.5));
        gc.strokeArc(x - r * 0.4, y - r * 0.4 + shift / 2, s * 0.45, s * 0.25, 20, 140, ArcType.OPEN);
        gc.setFill(Color.color(1, 1, 1, 0.35));
        gc.fillOval(x - r * 0.3, y - r * 0.45, 5, 3);
    }

    private static void drawStar(GraphicsContext gc, double x, double y, double s, double time) {
        double bob = Math.sin(time * 4 + x * 0.05) * 2;
        double outer = s / 2 + 2;
        double inner = outer * 0.45;
        double rotation = time * 1.5;
        gc.setFill(Color.color(1, 0.85, 0.1, 0.25 + 0.15 * Math.sin(time * 5)));
        gc.fillOval(x - outer - 6, y - outer - 6 + bob, (outer + 6) * 2, (outer + 6) * 2);

        double[] xs = new double[10];
        double[] ys = new double[10];
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? outer : inner;
            double a = rotation + Math.PI * i / 5 - Math.PI / 2;
            xs[i] = x + Math.cos(a) * r;
            ys[i] = y + bob + Math.sin(a) * r;
        }
        gc.setFill(Color.web("#ffc107"));
        gc.fillPolygon(xs, ys, 10);
        gc.setStroke(Color.web("#ff8f00"));
        gc.setLineWidth(1.5);
        gc.strokePolygon(xs, ys, 10);
        gc.setFill(Color.web("#fff8e1", 0.9));
        gc.fillOval(x - 3, y - 4 + bob, 4, 4);
    }
}
