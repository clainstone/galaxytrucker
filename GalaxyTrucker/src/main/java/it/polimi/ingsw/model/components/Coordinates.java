package it.polimi.ingsw.model.components;

import java.io.Serializable;

/**
 * Class of Coordinates.
 * Represents a position on a grid using x (row) and y (column) coordinates.
 * This is an immutable class to ensure consistency in ship component placement.
 *
 * @author Giosia Pacilli
 */
public class Coordinates implements Serializable {
    private int x;
    private int y;
    /**
     * Constructor of Coordinates.
     * Construct a coordinate pair for grid positioning.
     * @param x the row index
     * @param y the column index
     */
    public Coordinates(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     *Default constructor
     */
    public Coordinates(){}
    /**
     * Gets the row index (X-coordinates)
     */
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    /**
     * Gets the column index (Y-coordinates)
     */
    public int getY() { return y; }
    public void setY(int y) {
    }

    @Override
    public String toString() {
        return getX() + " " + getY();
    }


}