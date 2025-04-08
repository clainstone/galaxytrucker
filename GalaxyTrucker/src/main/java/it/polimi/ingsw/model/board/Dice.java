package it.polimi.ingsw.model.board;

import java.util.Random;
/**Represents game's dice
 * @author alessandro
 */
public class Dice {
    /**
     * Class constructor
     */
    public Dice(){}
    /**
     * Used to roll the dice
     * @return the random value resulting from the roll of the dice
     */
    public int rollDice(){
        return  new Random().nextInt(6) + 1;
    }
}
