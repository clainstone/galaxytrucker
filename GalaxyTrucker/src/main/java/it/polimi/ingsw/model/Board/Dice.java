package it.polimi.ingsw.model.Board;

import java.io.Serializable;
import java.util.Random;
/**Represents game's dice
 * @author alessandro
 */
public class Dice implements Serializable {
    /**
     * Class constructor
     */
    private int currValue;

    /**
     * No-args constructor
     */
    public Dice(){}

    /**
     * Class constructor
     * @param currValue the start value to be set
     */
    public Dice(int currValue) {
        this.currValue = currValue;
    }

    /**
     * Used to roll the dice
     * @return the random value resulting from the roll of the dice
     */
    public synchronized void rollDice(){
        currValue = new Random().nextInt(6) + 1;
    }

    public synchronized int getCurrValue(){
        return currValue;
    }
}
