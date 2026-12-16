package scenery;

import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** A city building seen from above: its roof, with AC units, tanks, gardens or a helipad. */
public class Building extends SceneryElement {

    private static final String[] ROOF_COLORS = {
        "#8d6e63", "#78909c", "#a1887f", "#b0bec5", "#607d8b", "#9e8f80", "#c5b8a5", "#6d7b86"
    };

    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private final Color roof;
    private final int style;
    private final long seed;

    public Building(double x, double y, double width, double height, Random random) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.roof = Color.web(ROOF_COLORS[random.nextInt(ROOF_COLORS.length)]);
        int s = random.nextInt(4);
        if (width >= 70 && height >= 70 && random.nextInt(3) == 0) {
            s = 4;      // big buildings sometimes have a helipad
        }
        this.style = s;
        this.seed = random.nextLong();
    }

    @Override
    public void draw(GraphicsContext gc) {
        // shadow
        gc.setFill(Color.color(0, 0, 0, 0.35));
        gc.fillRect(x + 6, y + 6, width, height);

        // roof with darker border and a parapet line
        gc.setFill(roof.darker());
        gc.fillRect(x, y, width, height);
        gc.setFill(roof);
        gc.fillRect(x + 2, y + 2, width - 4, height - 4);
        gc.setStroke(roof.brighter());
        gc.setLineWidth(1);
        gc.strokeRect(x + 4.5, y + 4.5, width - 9, height - 9);

        Random random = new Random(seed);
        switch (style) {
            case 0:
                drawAcUnits(gc, random);
                break;
            case 1:
                drawWaterTank(gc, random);
                break;
            case 2:
                drawGarden(gc, random);
                break;
            case 3:
                drawSkylights(gc);
                break;
            default:
                drawHelipad(gc);
                break;
        }
    }

    private void drawAcUnits(GraphicsContext gc, Random random) {
        int count = 2 + random.nextInt(4);
        for (int i = 0; i < count; i++) {
            double ux = x + 8 + random.nextDouble() * Math.max(1, width - 24);
            double uy = y + 8 + random.nextDouble() * Math.max(1, height - 24);
            gc.setFill(Color.web("#cfd8dc"));
            gc.fillRect(ux, uy, 12, 10);
            gc.setStroke(Color.web("#78909c"));
            gc.setLineWidth(1);
            gc.strokeRect(ux, uy, 12, 10);
            gc.setFill(Color.web("#455a64"));
            gc.fillOval(ux + 3, uy + 2, 6, 6);
        }
    }

    private void drawWaterTank(GraphicsContext gc, Random random) {
        double r = Math.min(width, height) * 0.22;
        double cx = x + width * (0.3 + random.nextDouble() * 0.4);
        double cy = y + height * (0.3 + random.nextDouble() * 0.4);
        gc.setFill(Color.color(0, 0, 0, 0.25));
        gc.fillOval(cx - r + 3, cy - r + 3, r * 2, r * 2);
        gc.setFill(Color.web("#90a4ae"));
        gc.fillOval(cx - r, cy - r, r * 2, r * 2);
        gc.setStroke(Color.web("#546e7a"));
        gc.setLineWidth(1.5);
        gc.strokeOval(cx - r * 0.6, cy - r * 0.6, r * 1.2, r * 1.2);
        gc.strokeLine(cx, cy, x + width - 6, cy);
    }

    private void drawGarden(GraphicsContext gc, Random random) {
        gc.setFill(Color.web("#558b2f"));
        gc.fillRect(x + 8, y + 8, width - 16, height - 16);
        gc.setFill(Color.web("#7cb342"));
        for (int i = 0; i < 6; i++) {
            double r = 3 + random.nextDouble() * 4;
            gc.fillOval(x + 10 + random.nextDouble() * (width - 26), y + 10 + random.nextDouble() * (height - 26),
                    r * 2, r * 2);
        }
        gc.setFill(Color.web("#ffeb3b"));
        for (int i = 0; i < 5; i++) {
            gc.fillOval(x + 10 + random.nextDouble() * (width - 22), y + 10 + random.nextDouble() * (height - 22), 3, 3);
        }
    }

    private void drawSkylights(GraphicsContext gc) {
        gc.setFill(Color.web("#b3e5fc", 0.85));
        double stripW = Math.max(4, width / 8);
        for (double sx = x + 9; sx + stripW < x + width - 8; sx += stripW * 2) {
            gc.fillRect(sx, y + 9, stripW, height - 18);
        }
    }

    private void drawHelipad(GraphicsContext gc) {
        double size = Math.min(width, height) - 18;
        double cx = x + width / 2;
        double cy = y + height / 2;
        gc.setFill(Color.web("#37474f"));
        gc.fillRect(cx - size / 2, cy - size / 2, size, size);
        gc.setStroke(Color.web("#ffd740"));
        gc.setLineWidth(2.5);
        gc.strokeOval(cx - size * 0.38, cy - size * 0.38, size * 0.76, size * 0.76);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, size * 0.4));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("H", cx, cy + size * 0.14);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    /** True if the rectangle (with a gap) touches this building. */
    public boolean intersects(double rx, double ry, double rw, double rh, double gap) {
        return rx < x + width + gap && rx + rw + gap > x && ry < y + height + gap && ry + rh + gap > y;
    }

    @Override
    public boolean overlaps(double px, double py, double margin) {
        return px >= x - margin && px <= x + width + margin && py >= y - margin && py <= y + height + margin;
    }
}
