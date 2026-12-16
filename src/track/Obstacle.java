package track;

import model.Vehicle;

/** An obstacle stays on the track and lets each vehicle react in its own way. */
public abstract class Obstacle extends TrackObject {

    protected Obstacle(double x, double y, double size) {
        super(x, y, size);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.onCollision();
    }
}
