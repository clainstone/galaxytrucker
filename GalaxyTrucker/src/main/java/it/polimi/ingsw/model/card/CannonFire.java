package it.polimi.ingsw.model.card;

/**
 * @author Alessandro Palliccia
 */
public class CannonFire {
    Direction direction;
    Size size;

    public CannonFire() {}

    public void setDirection(Direction direction) {
        this.direction = direction;
    }
    public Direction getDirection() {
        return direction;
    }

    public Size getSize() {
        return size;
    }
    public void setSize(Size size) {
        this.size = size;
    }
}
