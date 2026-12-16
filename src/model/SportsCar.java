package model;

/** Fast car with strong acceleration, but it loses control after a crash. */
public class SportsCar extends Vehicle {

    public SportsCar(double startX, double startY, double startHeading) {
        super("Sports Car", 360, 230, 165, startX, startY, startHeading);
    }

    @Override
    public void onCollision() {
        reduceSpeed(0.6);
        loseControl(0.7);
    }

    @Override
    public String getSpecialEffect() {
        return "Loses more control after hitting an obstacle";
    }
}
