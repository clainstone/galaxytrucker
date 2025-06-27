package it.polimi.ingsw.model.Board;

import java.io.Serial;
import java.io.Serializable;
import java.util.Random;

public class ConcreteDice implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private int value;

    public ConcreteDice() {
        value = 1;
    }

    public void roll() {
        value = new Random().nextInt(6) + 1;
    }

    public int getValue() {
        return value;
    }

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
