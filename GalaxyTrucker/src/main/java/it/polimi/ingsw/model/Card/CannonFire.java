package it.polimi.ingsw.model.Card;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author Alessandro Palliccia
 */
public class CannonFire implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    Direction direction;
    Size size;

    /**
     * Empty Class constructor
     */
    public CannonFire() {
    }

    /**
     * class constructor
     * @param direction {@link Direction}.
     * @param size size of the cannon fire
     */
    public CannonFire(Direction direction, Size size) {
        this.direction = direction;
        this.size = size;
    }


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

    @Override
    public String toString() {
        return "CannonFire: " + direction + " " + size;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CannonFire that = (CannonFire) o;
        return direction == that.direction && size == that.size;
    }
}
