package track;

import model.Vehicle;

/** Speed pad: a 2 second speed increase. The pad stays on the track. */
public class Boost extends TrackObject {

    public static final double DURATION = 2.0;

    public Boost(double x, double y) {
        super(x, y, 34);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.activateBoost(DURATION);
    }

    @Override
    public ObjectKind getKind() {
        return ObjectKind.BOOST;
    }
}
