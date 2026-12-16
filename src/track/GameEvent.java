package track;

import model.Player;

/** Something that happened during a frame (a crash, a boost, a bonus, a lap...). */
public class GameEvent {

    private final EventType type;
    private final double x;
    private final double y;
    private final Player player;

    public GameEvent(EventType type, double x, double y, Player player) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.player = player;
    }

    public EventType getType() { return type; }
    public double getX() { return x; }
    public double getY() { return y; }
    public Player getPlayer() { return player; }
}
