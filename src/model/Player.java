package model;

/** One racer: a name, the chosen vehicle and the finish time. */
public class Player {

    private final int number;
    private final String name;
    private final VehicleType vehicleType;
    private final Vehicle vehicle;
    private double finishTime = -1;

    public Player(int number, String name, VehicleType vehicleType, Vehicle vehicle) {
        this.number = number;
        this.name = name;
        this.vehicleType = vehicleType;
        this.vehicle = vehicle;
    }

    public int getNumber() { return number; }
    public String getName() { return name; }
    public VehicleType getVehicleType() { return vehicleType; }
    public Vehicle getVehicle() { return vehicle; }
    public double getFinishTime() { return finishTime; }
    public boolean hasFinished() { return finishTime >= 0; }

    public void setFinishTime(double seconds) {
        if (seconds >= 0 && finishTime < 0) {
            finishTime = seconds;
        }
    }
}
