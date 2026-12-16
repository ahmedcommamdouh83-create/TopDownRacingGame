package model;

/** The vehicles a player can pick on the selection screen. */
public enum VehicleType {
    SPORTS_CAR("Sports Car"),
    TRUCK("Truck"),
    BIKE("Bike");

    private final String displayName;

    VehicleType(String displayName) {
        this.displayName = displayName;
    }

    public Vehicle create(double x, double y, double heading) {
        switch (this) {
            case TRUCK:
                return new Truck(x, y, heading);
            case BIKE:
                return new Bike(x, y, heading);
            default:
                return new SportsCar(x, y, heading);
        }
    }

    /** A vehicle used only to read the stats for the menu. */
    public Vehicle sample() {
        return create(0, 0, 0);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
