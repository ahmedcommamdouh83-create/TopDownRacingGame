package track;

/** Small traffic cone. */
public class Cone extends Obstacle {

    public Cone(double x, double y) {
        super(x, y, 18);
    }

    @Override
    public ObjectKind getKind() {
        return ObjectKind.CONE;
    }
}
