package it.polimi.ingsw.model.Card;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author Alessandro Palliccia
 */
public class Meteor implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Size meteorSize;
    private Direction meteorDirection;

    /**
     * emptyu class constructor
     */
    public Meteor() {
    }

    /**
     * setter of the meteorsize
     * @param meteorSize
     */
    public void setMeteorSize(Size meteorSize) {
        this.meteorSize = meteorSize;
    }

    /**
     * getter of the meteorsize
     * @return meteor size
     */
    public Size getMeteorSize() {
        return meteorSize;
    }

    /**
     * setter of the meteorDirection.
     * @param meteorDirection
     */
    public void setMeteorDirection(Direction meteorDirection) {
        this.meteorDirection = meteorDirection;
    }

    /**
     * getter of the MeteorDirection.
     * @return meteorDirection
     */
    public Direction getMeteorDirection() {
        return meteorDirection;
    }

    @Override
    public String toString() {
        return "Meteor: " + meteorDirection + " " + meteorSize;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Meteor that = (Meteor) o;
        return meteorDirection == that.meteorDirection && meteorSize == that.meteorSize;
    }
}