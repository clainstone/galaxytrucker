package it.polimi.ingsw.model.Board;

import java.io.Serial;
import java.io.Serializable;
import java.util.Random;

/**
 * represents the actual dice used during the Cards' phases.
 */
public class ConcreteDice implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private int value;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * sets the value attribute to 1
     */
    public ConcreteDice() {
        value = 1;
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * the roll method, gets a random value between 1 and 6.
     */
    public void roll() {
        value = new Random().nextInt(6) + 1;
    }

/*================================GETTERS AREA==================================*/
    /**
     * getter value
     *
     * @return the value of the dice
     */
    public int getValue() {
        return value;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * clones the concrete dice and sets his value the same
     *
     * @return a clone of the dice
     */
    @Override
    public ConcreteDice clone() {
        try {
            ConcreteDice clone = (ConcreteDice) super.clone();
            clone.value = value;
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
}
