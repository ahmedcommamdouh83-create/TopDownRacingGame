package model;

/**
 * Base class for every vehicle in the race.
 * Pure game logic: no JavaFX classes are used here.
 * Coordinates are in pixels, speeds in pixels per second, heading in degrees
 * (0 = facing right, 90 = facing down, because the screen y axis points down).
 */
public abstract class Vehicle {

    private static final double BOOST_MULTIPLIER = 1.45;
    private static final double COAST_DRAG = 140;

    private final String name;
    private final double maxSpeed;
    private final double acceleration;
    private final double handling;

    private double x;
    private double y;
    private double heading;
    private double speed;

    private int lap;
    private int currentCheckpoint;
    private int bonusCount;

    private double boostTime;
    private double slideTime;
    private double surfaceGrip = 1.0;

    private boolean accelPressed;
    private boolean brakePressed;
    private boolean leftPressed;
    private boolean rightPressed;

    protected Vehicle(String name, double maxSpeed, double acceleration, double handling,
                      double startX, double startY, double startHeading) {
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        this.x = startX;
        this.y = startY;
        this.heading = startHeading;
    }

    // ===== Controls: called every frame while a key is held =====
    public void accelerate() { accelPressed = true; }
    public void brake()      { brakePressed = true; }
    public void steerLeft()  { leftPressed = true; }
    public void steerRight() { rightPressed = true; }

    /** Moves the vehicle forward in time by dt seconds. */
    public void update(double dt) {
        boolean sliding = slideTime > 0;
        double limit = getCurrentMaxSpeed();

        if (sliding) {
            // On oil (or after a hard crash) the vehicle keeps sliding and only slowly loses speed
            speed *= Math.max(0, 1 - 0.35 * dt);
        } else if (accelPressed && !brakePressed) {
            speed += acceleration * dt;                      // speed grows gradually
        } else if (brakePressed) {
            if (speed > 0) {
                speed -= acceleration * 2.2 * dt;            // braking
            } else {
                speed -= acceleration * 0.6 * dt;            // reversing
            }
        } else {
            coast(dt);
        }

        if (speed > limit) {
            // after a boost ends or on grass, the speed drops back towards the normal limit
            speed = Math.max(limit, speed - acceleration * 2.5 * dt);
        }
        double reverseLimit = -maxSpeed * 0.35 * surfaceGrip;
        if (speed < reverseLimit) {
            speed = reverseLimit;
        }

        if (!sliding) {
            // turning needs some speed, and handling decides how fast the vehicle turns
            double turnFactor = Math.min(1.0, Math.abs(speed) / 80.0);
            double direction = speed >= 0 ? 1 : -1;
            if (leftPressed) {
                heading -= handling * turnFactor * direction * dt;
            }
            if (rightPressed) {
                heading += handling * turnFactor * direction * dt;
            }
            heading = normalizeAngle(heading);
        }

        double rad = Math.toRadians(heading);
        x += Math.cos(rad) * speed * dt;
        y += Math.sin(rad) * speed * dt;

        boostTime = Math.max(0, boostTime - dt);
        slideTime = Math.max(0, slideTime - dt);

        accelPressed = false;
        brakePressed = false;
        leftPressed = false;
        rightPressed = false;
    }

    private void coast(double dt) {
        double drag = COAST_DRAG * dt;
        if (Math.abs(speed) <= drag) {
            speed = 0;
        } else {
            speed -= Math.signum(speed) * drag;
        }
    }

    private static double normalizeAngle(double angle) {
        angle %= 360;
        if (angle < 0) {
            angle += 360;
        }
        return angle;
    }

    // ===== Each vehicle type reacts to obstacles in its own way =====
    public abstract void onCollision();

    public abstract String getSpecialEffect();

    // ===== Effects used by the track objects =====
    public void activateBoost(double seconds) {
        boostTime = Math.max(boostTime, seconds);
        double kick = Math.max(speed, 0) + maxSpeed * 0.35;
        speed = Math.min(getCurrentMaxSpeed(), kick);
    }

    public void activateOil(double seconds) {
        slideTime = Math.max(slideTime, seconds);
    }

    /**
     * Pushes the vehicle away from a solid obstacle (like a rock) at (fromX, fromY),
     * so it can never get stuck inside it.
     */
    public void bounceBack(double fromX, double fromY) {
        double dx = x - fromX;
        double dy = y - fromY;
        double dist = Math.hypot(dx, dy);
        if (dist < 0.001) {
            double rad = Math.toRadians(heading);
            dx = -Math.cos(rad);
            dy = -Math.sin(rad);
            dist = 1;
        }
        x += dx / dist * 14;
        y += dy / dist * 14;
        speed = -speed * 0.3;
    }

    /** Called every frame while the vehicle rubs against a track wall. */
    public void scrapeWall() {
        if (Math.abs(speed) > maxSpeed * 0.5) {
            speed *= 0.9;
        }
    }

    /** Called when the vehicle hits the edge of the screen. */
    public void hitWall() {
        speed = -speed * 0.25;
    }

    public void addBonus() {
        bonusCount++;
    }

    // ===== Helpers for the subclasses =====
    protected void reduceSpeed(double keepFraction) {
        double k = Math.max(0, Math.min(1, keepFraction));
        speed *= k;
    }

    protected void loseControl(double seconds) {
        slideTime = Math.max(slideTime, seconds);
    }

    // ===== Controlled setters =====
    public void setPosition(double newX, double newY) {
        this.x = newX;
        this.y = newY;
    }

    /** 1.0 on the road, smaller on grass. Always kept between 0.2 and 1.0. */
    public void setSurfaceGrip(double grip) {
        this.surfaceGrip = Math.max(0.2, Math.min(1.0, grip));
    }

    public void stop() {
        speed = 0;
    }

    public void nextCheckpoint() {
        currentCheckpoint++;
    }

    public void completeLap() {
        lap++;
        currentCheckpoint = 0;
    }

    // ===== Getters =====
    public double getCurrentMaxSpeed() {
        double limit = maxSpeed * surfaceGrip;
        if (boostTime > 0) {
            limit *= BOOST_MULTIPLIER;
        }
        return limit;
    }

    public String getName() { return name; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getHeading() { return heading; }
    public double getSpeed() { return speed; }
    public int getLap() { return lap; }
    public int getCurrentCheckpoint() { return currentCheckpoint; }
    public int getBonusCount() { return bonusCount; }
    public boolean isBoosted() { return boostTime > 0; }
    public boolean isSliding() { return slideTime > 0; }
    public double getBoostTimeLeft() { return boostTime; }
}
