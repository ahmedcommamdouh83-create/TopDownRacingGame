package track;

/** An invisible area that must be crossed in order. */
public class Checkpoint {

    private final int index;
    private final Hitbox area;

    public Checkpoint(int index, Hitbox area) {
        this.index = index;
        this.area = area;
    }

    public int getIndex() { return index; }
    public Hitbox getArea() { return area; }
}
