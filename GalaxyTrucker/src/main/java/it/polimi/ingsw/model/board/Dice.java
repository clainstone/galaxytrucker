package it.polimi.ingsw.model.board;

import java.util.Random;
/**Represents game's dice
 * @author alessandro
 */
public class Dice {
    private Random random;
    /**
     * Class constructor
     */
    public Dice(){
        random = new Random();
    }
    /**
     * Used to roll the dice
     * @return the random value resulting from the roll of the dice
     */
    public int rollDice(){
        return random.nextInt(6) + 1;
    }
}
