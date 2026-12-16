package ui;

import model.VehicleType;

/** What was chosen on the selection screen (kept so Restart can reuse it). */
public class RaceSettings {

    private final String player1Name;
    private final VehicleType player1Vehicle;
    private final String player2Name;
    private final VehicleType player2Vehicle;
    private final int laps;

    public RaceSettings(String player1Name, VehicleType player1Vehicle,
                        String player2Name, VehicleType player2Vehicle, int laps) {
        this.player1Name = player1Name;
        this.player1Vehicle = player1Vehicle;
        this.player2Name = player2Name;
        this.player2Vehicle = player2Vehicle;
        this.laps = laps;
    }

    public String getPlayer1Name() { return player1Name; }
    public VehicleType getPlayer1Vehicle() { return player1Vehicle; }
    public String getPlayer2Name() { return player2Name; }
    public VehicleType getPlayer2Vehicle() { return player2Vehicle; }
    public int getLaps() { return laps; }
}
