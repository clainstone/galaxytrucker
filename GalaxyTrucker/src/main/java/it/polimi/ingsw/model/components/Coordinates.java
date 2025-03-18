package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

public class Coordinates {
    private final int x;
    private final int y;

    /**
     *
     * @param x
     * @param y
     */
    public Coordinates(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Getter X
     * @return x
     */
    public int getX() { return x; }

    /**
     * Getter Y
     * @return y
     */
    public int getY() { return y; }
}