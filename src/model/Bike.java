package model;

/** Light and agile, but hitting an obstacle costs a lot of speed. */
public class Bike extends Vehicle {

    public Bike(double startX, double startY, double startHeading) {
        super("Bike", 240, 160, 210, startX, startY, startHeading);
    }

    @Override
    public void onCollision() {
        reduceSpeed(0.2);
        loseControl(0.15);
    }

    @Override
    public String getSpecialEffect() {
        return "Hitting an obstacle costs more speed";
    }
}
