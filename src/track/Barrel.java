package track;

import model.Vehicle;

/** Heavy barrel: slows the vehicle down, then a bit more. */
public class Barrel extends Obstacle {

    public Barrel(double x, double y) {
        super(x, y, 24);
    }

    @Override
    public void applyEffect(Vehicle v) {
        super.applyEffect(v);
        v.activateOil(0.2);
    }

    @Override
    public ObjectKind getKind() {
        return ObjectKind.BARREL;
    }
}
