package it.polimi.ingsw.model.card;

/**
 * @author Alessandro Palliccia
 */
public class Meteor {
    private Size meteorSize;
    private Direction meteorDirection;

    public Meteor() {
    }

    public void setMeteorSize(Size meteorSize) {
        this.meteorSize = meteorSize;
    }
    public Size getMeteorSize() {
        return meteorSize;
    }

    public void setMeteorDirection(Direction meteorDirection) {
        this.meteorDirection = meteorDirection;
    }
    public Direction getMeteorDirection() {
        return meteorDirection;
    }
}