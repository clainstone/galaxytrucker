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

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * emptyu class constructor
     */
    public Meteor() {
    }

/*================================GETTERS AREA==================================*/
    public Size getMeteorSize() {
        return meteorSize;
    }

    public Direction getMeteorDirection() {
        return meteorDirection;
    }

//*================================SETTERS AREA==================================*/
    public void setMeteorSize(Size meteorSize) {
        this.meteorSize = meteorSize;
    }

    public void setMeteorDirection(Direction meteorDirection) {
        this.meteorDirection = meteorDirection;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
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