package it.polimi.ingsw.model.Board;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.model.DtoStateConvertible;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.components.ComponentPool;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serializable;
import java.util.Random;
/**Represents game's dice
 * @author alessandro
 */
@JsonAutoDetect(getterVisibility = JsonAutoDetect.Visibility.PUBLIC_ONLY)
public class Dice implements Serializable, DtoTransformingCloneable {

    private Integer currValue;
    private static final Logger logger = LogManager.getLogger(Dice.class);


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
    @JsonProperty("currValue")
    public synchronized void rollDice(){
        currValue = new Random().nextInt(6) + 1;
        currValue = currValue + new Random().nextInt(6) + 1;
    }

    /**
     * Retrieves the current value of the dice.
     *
     * @return the current value of the dice as an integer
     */
   public synchronized int getCurrValue(){
        return currValue;
    }

    @Override
    public String toString(){
        return currValue.toString();
    }

    @Override
    public Dice clone(){
        try{
            Dice dice = (Dice) super.clone();
            dice.currValue = currValue;
            return dice;
        }
        catch (CloneNotSupportedException e){
            logger.error("Dice clone not supported", e);
            throw new RuntimeException();
        }
    }

}
