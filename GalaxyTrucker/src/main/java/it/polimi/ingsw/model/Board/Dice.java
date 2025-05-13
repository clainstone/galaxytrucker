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
    private Integer currValue;

    private volatile boolean isDiceRolled;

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
    public synchronized void rollDice(){
        currValue = new Random().nextInt(6) + 1;
        currValue = currValue + new Random().nextInt(6) + 1;
    }

    public synchronized int getCurrValue(){
        return currValue;
    }

    /**
     * Sets the rolled status of the dice.
     * @param isDiceRolled the new rolled status to set; true if the dice has been rolled, false otherwise
     */
    public void setRolledStatus(boolean isDiceRolled){
        this.isDiceRolled = isDiceRolled;
    }

    /**
     * Checks if the dice has been rolled.
     * @return true if the dice has been rolled, false otherwise
     */
    public boolean isRolled(){
        return isDiceRolled;
    }

    @Override
    public String toString(){
        return currValue.toString();
    }
}
