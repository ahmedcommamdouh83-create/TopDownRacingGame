package track;

/** The kinds of track objects. The UI uses this only to choose how to draw them. */
public enum ObjectKind {
    CONE(EventType.CRASH),
    BARREL(EventType.CRASH),
    ROCK(EventType.CRASH),
    BOOST(EventType.BOOST),
    OIL(EventType.OIL),
    BONUS(EventType.BONUS);

    private final EventType eventType;

    ObjectKind(EventType eventType) {
        this.eventType = eventType;
    }

    public EventType getEventType() {
        return eventType;
    }
}
