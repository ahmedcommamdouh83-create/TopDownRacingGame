package track;

import model.Vehicle;

/** Oil spill: the vehicle loses steering for 1 second and keeps sliding. */
public class OilSpill extends TrackObject {

    public static final double SLIDE_TIME = 1.0;

    public OilSpill(double x, double y) {
        super(x, y, 34);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.activateOil(SLIDE_TIME);
    }

    @Override
    public ObjectKind getKind() {
        return ObjectKind.OIL;
    }
}
