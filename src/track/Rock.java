package track;

import model.Vehicle;

/** Solid rock: the vehicle reacts to the crash and also bounces back. */
public class Rock extends Obstacle {

    public Rock(double x, double y) {
        super(x, y, 30);
    }

    @Override
    public void applyEffect(Vehicle v) {
        super.applyEffect(v);
        v.bounceBack(getX(), getY());
    }

    @Override
    public ObjectKind getKind() {
        return ObjectKind.ROCK;
    }
}
