package track;

import model.Vehicle;

/**
 * Base class for everything placed on the track.
 * The race loop only calls applyEffect(), so each subclass decides what happens (polymorphism).
 */
public abstract class TrackObject {

    private final double x;
    private final double y;
    private final double size;
    private boolean active = true;
    private double respawnTimer;

    protected TrackObject(double x, double y, double size) {
        this.x = x;
        this.y = y;
        this.size = size;
    }

    public abstract void applyEffect(Vehicle v);

    public abstract ObjectKind getKind();

    public void update(double dt) {
        if (!active) {
            respawnTimer -= dt;
            if (respawnTimer <= 0) {
                active = true;
            }
        }
    }

    /** Hides the object for some seconds (used by collectible bonuses). */
    protected void deactivate(double respawnSeconds) {
        active = false;
        respawnTimer = respawnSeconds;
    }

    public Hitbox getHitbox() {
        return Hitbox.centered(x, y, size, size);
    }

    public boolean isActive() { return active; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getSize() { return size; }
}
