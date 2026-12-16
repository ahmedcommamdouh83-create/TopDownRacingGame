package ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.VehicleType;

/** Draws the vehicles from above. The shape is rotated to match the heading. */
public final class VehicleRenderer {

    private VehicleRenderer() {
    }

    public static void draw(GraphicsContext gc, VehicleType type, Color color,
                            double x, double y, double headingDeg, double scale,
                            boolean boosted, double time) {
        gc.save();
        gc.translate(x, y);
        gc.rotate(headingDeg);
        gc.scale(scale, scale);

        double halfLength = type == VehicleType.TRUCK ? 24 : (type == VehicleType.BIKE ? 17 : 20);
        if (boosted) {
            drawFlame(gc, halfLength, time);
        }

        switch (type) {
            case TRUCK:
                drawTruck(gc, color);
                break;
            case BIKE:
                drawBike(gc, color);
                break;
            default:
                drawSportsCar(gc, color);
                break;
        }
        gc.restore();
    }

    private static void drawFlame(GraphicsContext gc, double halfLength, double time) {
        double flicker = 6 + Math.sin(time * 40) * 4;
        gc.setFill(Color.web("#ff6d00", 0.85));
        gc.fillPolygon(new double[]{-halfLength, -halfLength - 16 - flicker, -halfLength},
                new double[]{-6, 0, 6}, 3);
        gc.setFill(Color.web("#ffee58", 0.95));
        gc.fillPolygon(new double[]{-halfLength, -halfLength - 8 - flicker / 2, -halfLength},
                new double[]{-3, 0, 3}, 3);
    }

    private static void wheel(GraphicsContext gc, double x, double y, double w, double h) {
        gc.setFill(Color.web("#151515"));
        gc.fillRoundRect(x, y, w, h, 3, 3);
    }

    private static void drawSportsCar(GraphicsContext gc, Color color) {
        gc.setFill(Color.color(0, 0, 0, 0.3));
        gc.fillRoundRect(-19, -9, 42, 22, 12, 12);

        wheel(gc, -15, -12, 9, 4);
        wheel(gc, 7, -12, 9, 4);
        wheel(gc, -15, 8, 9, 4);
        wheel(gc, 7, 8, 9, 4);

        gc.setFill(color);
        gc.fillRoundRect(-20, -10, 40, 20, 12, 12);
        gc.setFill(color.darker());
        gc.fillRoundRect(-23, -11, 5, 22, 3, 3);                  // spoiler
        gc.setFill(Color.color(1, 1, 1, 0.8));
        gc.fillRect(-20, -2.2, 40, 4.4);                         // racing stripe
        gc.setFill(Color.web("#1c2733"));
        gc.fillRoundRect(2, -7.5, 9, 15, 4, 4);                  // windshield
        gc.fillRoundRect(-12, -6.5, 6, 13, 3, 3);                // rear window
        gc.setFill(Color.web("#90caf9", 0.5));
        gc.fillRect(4, -6, 2, 12);
        gc.setFill(Color.web("#fff59d"));
        gc.fillOval(16, -8, 4, 4);                               // headlights
        gc.fillOval(16, 4, 4, 4);
    }

    private static void drawTruck(GraphicsContext gc, Color color) {
        gc.setFill(Color.color(0, 0, 0, 0.3));
        gc.fillRoundRect(-22, -10, 50, 25, 6, 6);

        wheel(gc, -20, -14, 9, 4);
        wheel(gc, -9, -14, 9, 4);
        wheel(gc, 12, -14, 8, 4);
        wheel(gc, -20, 10, 9, 4);
        wheel(gc, -9, 10, 9, 4);
        wheel(gc, 12, 10, 8, 4);

        gc.setFill(Color.web("#cfd8dc"));
        gc.fillRoundRect(-24, -12, 32, 24, 4, 4);                // cargo box
        gc.setStroke(Color.web("#90a4ae"));
        gc.setLineWidth(1);
        for (int i = 0; i < 4; i++) {
            gc.strokeLine(-20 + i * 7, -11, -20 + i * 7, 11);
        }
        gc.setFill(color);
        gc.fillRoundRect(9, -12, 15, 24, 6, 6);                  // cab
        gc.setFill(Color.web("#1c2733"));
        gc.fillRoundRect(17, -9, 5, 18, 2, 2);                   // windshield
        gc.setFill(Color.web("#fff59d"));
        gc.fillRect(23, -10, 2, 4);
        gc.fillRect(23, 6, 2, 4);
    }

    private static void drawBike(GraphicsContext gc, Color color) {
        gc.setFill(Color.color(0, 0, 0, 0.3));
        gc.fillOval(-16, -4, 36, 11);

        gc.setFill(Color.web("#151515"));
        gc.fillRoundRect(8, -3, 11, 6, 5, 5);                    // front wheel
        gc.fillRoundRect(-18, -3.5, 12, 7, 5, 5);                // back wheel

        gc.setFill(color);
        gc.fillRoundRect(-10, -4.5, 22, 9, 6, 6);                // body
        gc.setStroke(Color.web("#424242"));
        gc.setLineWidth(2);
        gc.strokeLine(9, -7, 9, 7);                              // handlebar
        gc.setFill(color.darker());
        gc.fillOval(-6, -7, 11, 14);                             // rider shoulders
        gc.setFill(Color.web("#fafafa"));
        gc.fillOval(-3, -4.5, 9, 9);                             // helmet
        gc.setFill(Color.web("#1c2733"));
        gc.fillRect(3, -3, 2, 6);                                // visor
    }
}
