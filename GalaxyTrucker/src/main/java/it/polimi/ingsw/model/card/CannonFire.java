package it.polimi.ingsw.model.card;

/**
 * @author Alessandro Palliccia
 */
public class CannonFire {
    Direction direction;
    Size size;
    public CannonFire(Direction direction, Size size) {
        this.direction = direction;
        this.size = size;
    }
    public Direction getDirection() {
        return direction;
    }
    public Size getSize() {
        return size;
    }
}
