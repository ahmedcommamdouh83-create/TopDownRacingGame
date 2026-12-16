package track;

import model.Vehicle;

/** Collectible star: adds 1 to the player's bonus counter and gives a short boost. */
public class BonusStar extends TrackObject {

    private static final double RESPAWN_TIME = 8.0;

    public BonusStar(double x, double y) {
        super(x, y, 22);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.addBonus();
        v.activateBoost(0.8);
        deactivate(RESPAWN_TIME);
    }

    @Override
    public ObjectKind getKind() {
        return ObjectKind.BONUS;
    }
}
