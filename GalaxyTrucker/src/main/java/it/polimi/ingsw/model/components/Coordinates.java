package it.polimi.ingsw.model.components;

import it.polimi.ingsw.model.DtoTransformingCloneable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;

/**
 * Class of Coordinates.
 * Represents a position on a grid using x (row) and y (column) coordinates.
 * This is an immutable class to ensure consistency in ship component placement.
 *
 * @author Giosia Pacilli
 */
public class Coordinates implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(Coordinates.class);

    private int x;
    private int y;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Constructor of Coordinates.
     * Construct a coordinate pair for grid positioning.
     *
     * @param x the row index
     * @param y the column index
     */
    public Coordinates(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Default constructor
     */
    public Coordinates() {
    }

/*================================GETTERS AREA==================================*/
    /**
     * Gets the row index (X-coordinates)
     */
    public int getX() {
        return x;
    }

    /**
     * Gets the column index (Y-coordinates)
     */
    public int getY() {
        return y;
    }

//*================================SETTERS AREA==================================*/
    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public String toString() {
        return getX() + " " + getY();
    }

    @Override
    public Coordinates clone() {
        try {
            Coordinates clone = (Coordinates) super.clone();
            clone.x = this.x;
            clone.y = this.y;
            return clone;
        } catch (CloneNotSupportedException e) {
            logger.error("Coordinates clone not supported", e);
            throw new RuntimeException();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Coordinates that = (Coordinates) o;
        return x == that.x && y == that.y;
    }

    public int hashCode() {
        return ((x + y) * (x + y + 1)) / 2 + y;
    }


}