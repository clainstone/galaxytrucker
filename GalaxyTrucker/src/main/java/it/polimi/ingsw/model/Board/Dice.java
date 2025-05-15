package it.polimi.ingsw.model.Board;

import java.io.Serializable;
import java.util.Random;
/**Represents game's dice
 * @author alessandro
 */
public class Dice implements Serializable {

    private Integer currValue;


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
     * Rolls dice two times and sums the result.
     */
    synchronized void rollDice(){
        currValue = new Random().nextInt(6) + 1;
        currValue = currValue + new Random().nextInt(6) + 1;
    }

    /**
     * Retrieves the current value of the dice.
     *
     * @return the current value of the dice as an integer
     */
    synchronized int getCurrValue(){
        return currValue;
    }

    @Override
    public String toString(){
        return currValue.toString();
    }
}
