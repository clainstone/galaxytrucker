package it.polimi.ingsw.model.card;

/**
 * @author Alessandro Palliccia
 */
public class Meteor {
    private Size meteorSize;
    private Direction meteorDirection;
    public Meteor(Size meteorSize, Direction meteorDirection) {
        this.meteorSize = meteorSize;
        this.meteorDirection = meteorDirection;
    }
    public Size getMeteorSize() {
        return meteorSize;
    }
    public Direction getMeteorDirection() {
        return meteorDirection;
    }
}
