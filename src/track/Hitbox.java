package track;

/** A simple axis-aligned rectangle used for collisions (no JavaFX). */
public class Hitbox {

    private final double x;
    private final double y;
    private final double width;
    private final double height;

    public Hitbox(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public static Hitbox centered(double centerX, double centerY, double width, double height) {
        return new Hitbox(centerX - width / 2, centerY - height / 2, width, height);
    }

    public boolean intersects(Hitbox other) {
        return x < other.x + other.width && x + width > other.x
                && y < other.y + other.height && y + height > other.y;
    }

    public boolean contains(double px, double py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
}
