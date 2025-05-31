package it.polimi.ingsw.model.Card;

import java.io.Serializable;

/**
 * @author Alessandro Palliccia
 */
public class Meteor implements Serializable {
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

    @Override
    public String toString() {
        return "Meteor: " + meteorDirection + " " + meteorSize;
    }
}