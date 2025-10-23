package it.polimi.ingsw.model.Board;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;


/**
 * Represents the container of two {@link ConcreteDice ConcreteDice} objects used in the game
 */
@JsonAutoDetect(getterVisibility = JsonAutoDetect.Visibility.PUBLIC_ONLY)
public class Dice implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(Dice.class);

    private ConcreteDice firstDice;
    private ConcreteDice secondDice;


/*================================CONSTRUCTORS AREA==================================*/
    /**
     * No-args class constructor
     */
    public Dice() {
        firstDice = new ConcreteDice();
        secondDice = new ConcreteDice();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Rolls both dice, generating new random values for each.
     * This method internally calls the {@code roll} method on each of the two {@link ConcreteDice} instances
     * to update their values to a random number between 1 and 6 (inclusive).
     */
    @JsonProperty("currValue")
    public void rollDice() {
        firstDice.roll();
        secondDice.roll();
    }

/*================================GETTERS AREA==================================*/
    /**
     * getter first dice
     *
     * @return the first dice
     */
    public ConcreteDice getFirstDice() {
        return firstDice;
    }

    /**
     * getter second dice
     *
     * @return the second dice
     */
    public ConcreteDice getSecondDice() {
        return secondDice;
    }

    /**
     * Retrieves the current value of the dice.
     *
     * @return the current value of the dice as an integer
     */
    public int getCurrValue() {
        return firstDice.getValue() + secondDice.getValue();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * convert the sum of the two dices to string
     *
     * @return tmp
     */
    @Override
    public String toString() {
        int tmp = firstDice.getValue() + secondDice.getValue();
        return Integer.toString(tmp);
    }

    @Override
    public Dice clone() {
        try {
            Dice clone = (Dice) super.clone();
            clone.firstDice = firstDice.clone();
            clone.secondDice = secondDice.clone();
            return clone;
        } catch (CloneNotSupportedException e) {
            logger.error("Dice clone not supported", e);
            throw new RuntimeException();
        }
    }
}
