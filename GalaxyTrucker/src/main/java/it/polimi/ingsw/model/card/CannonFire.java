package it.polimi.ingsw.model.card;

/**
 * @author Alessandro Palliccia
 */
public class CannonFire {
    Direction direction;
    Size size;
    public void setDirection(String direction) {
        this.direction = Direction.valueOf(direction);
    }
    public Size getSize() {
        return size;
    }
    public void setSize(String size) {
        this.size = Size.valueOf(size);
    }
}
