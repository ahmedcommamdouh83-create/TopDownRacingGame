package model;

/** Slow and heavy: obstacles slow it down much less. */
public class Truck extends Vehicle {

    public Truck(double startX, double startY, double startHeading) {
        super("Truck", 200, 110, 115, startX, startY, startHeading);
    }

    @Override
    public void onCollision() {
        reduceSpeed(0.88);
    }

    @Override
    public String getSpecialEffect() {
        return "Obstacles slow it down much less";
    }
}
