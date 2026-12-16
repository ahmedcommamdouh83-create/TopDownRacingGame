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

        double halfLength = type == VehicleType.TRUCK ? 24 : (type == VehicleType.BIKE ? 17 : 21);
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

    /** A low, sharp, wedge-shaped supercar. */
    private static void drawSportsCar(GraphicsContext gc, Color color) {
        double[] bodyX = {23, 17, 2, -16, -21, -21, -16, 2, 17, 23};
        double[] bodyY = {-3, -9, -11, -11, -8, 8, 11, 11, 9, 3};

        // shadow
        double[] shadowX = new double[bodyX.length];
        double[] shadowY = new double[bodyY.length];
        for (int i = 0; i < bodyX.length; i++) {
            shadowX[i] = bodyX[i] + 2;
            shadowY[i] = bodyY[i] + 3;
        }
        gc.setFill(Color.color(0, 0, 0, 0.35));
        gc.fillPolygon(shadowX, shadowY, bodyX.length);

        // wide tyres
        wheel(gc, -16, -13, 10, 4);
        wheel(gc, 8, -12.5, 9, 4);
        wheel(gc, -16, 9, 10, 4);
        wheel(gc, 8, 8.5, 9, 4);

        // body with darker edges and a lighter top
        gc.setFill(color.darker());
        gc.fillPolygon(bodyX, bodyY, bodyX.length);
        double[] topX = {21, 16, 2, -15, -19, -19, -15, 2, 16, 21};
        double[] topY = {-2, -7.5, -9.5, -9.5, -7, 7, 9.5, 9.5, 7.5, 2};
        gc.setFill(color);
        gc.fillPolygon(topX, topY, topX.length);

        // sharp hood crease
        gc.setStroke(color.darker());
        gc.setLineWidth(1);
        gc.strokeLine(21, 0, 10, 0);
        gc.strokeLine(19, -2.5, 11, -4.5);
        gc.strokeLine(19, 2.5, 11, 4.5);

        // angular cabin and glass
        gc.setFill(Color.web("#111820"));
        gc.fillPolygon(new double[]{10, 3, -9, -13, -13, -9, 3, 10},
                new double[]{-4.5, -7, -6.5, -4, 4, 6.5, 7, 4.5}, 8);
        gc.setFill(Color.web("#90caf9", 0.35));
        gc.fillPolygon(new double[]{9, 4, 4, 9}, new double[]{-4, -6, 6, 4}, 4);

        // side air intakes
        gc.setFill(Color.web("#1a1a1a"));
        gc.fillPolygon(new double[]{-3, -11, -7}, new double[]{-10.5, -10.5, -7.5}, 3);
        gc.fillPolygon(new double[]{-3, -11, -7}, new double[]{10.5, 10.5, 7.5}, 3);

        // engine cover slats
        gc.setStroke(Color.web("#1a1a1a"));
        gc.setLineWidth(1.2);
        for (int i = 0; i < 4; i++) {
            double x = -14.5 - i * 1.6;
            gc.strokeLine(x, -4, x, 4);
        }

        // mirrors
        gc.setFill(color.darker());
        gc.fillOval(4, -13, 4, 3);
        gc.fillOval(4, 10, 4, 3);

        // slim headlights and tail lights
        gc.setStroke(Color.web("#fffde7"));
        gc.setLineWidth(1.6);
        gc.strokeLine(20, -6.5, 15, -8.5);
        gc.strokeLine(20, 6.5, 15, 8.5);
        gc.setStroke(Color.web("#ff5252"));
        gc.setLineWidth(1.8);
        gc.strokeLine(-20.5, -7, -20.5, -2.5);
        gc.strokeLine(-20.5, 2.5, -20.5, 7);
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
