package it.polimi.ingsw.beans;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.DtoStateConvertible;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.Player.RocketColor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Represents a temporary cache for game state values and context information during gameplay.
 * Information stored in this bean is meant to be temporary and may be reset or updated
 * as the game progresses through different phases.
 */
@JsonIgnoreProperties("currentCard")
public class GameContextBean implements Serializable, DtoTransformingCloneable, DtoStateConvertible {
    @Serial
    private static final long serialVersionUID = 1L;
    private static Logger logger = LogManager.getLogger(GameContextBean.class);
    private String firstDeckHolder;
    private String secondDeckHolder;
    private String thirdDeckHolder;
    private HashMap<Integer, Planet> remainingPlanet;
    private ArrayList<RocketColor> remainingRocketColor;
    private boolean someoneSaidStart;
    private int currentTimerPosition;
    private transient Card currentCard;
    private CardDTO currentCardDTO;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that creates the rockets for the current game.
     */
    public GameContextBean() {
        ArrayList<RocketColor> rocketColors = new ArrayList<>();
        rocketColors.add(RocketColor.BLUE);
        rocketColors.add(RocketColor.RED);
        rocketColors.add(RocketColor.YELLOW);
        rocketColors.add(RocketColor.GREEN);
        setRemainingRocketColor(rocketColors);
    }

/*================================GETTERS AREA==================================*/
    /**
     * Retrieves the nickname of the player who is holding the first deck right now
     */
    public String getFirstDeckHolder() {
        return firstDeckHolder;
    }

    /**
     * Retrieves the nickname of the player who is holding the second deck right now
     */
    public String getSecondDeckHolder() {
        return secondDeckHolder;
    }

    /**
     * Retrieves the nickname of the player who is holding the third deck right now
     */
    public String getThirdDeckHolder() {
        return thirdDeckHolder;
    }

    /**
     * Gets the list of free planets during planet Card activation. A planet is free if nobody has chosen it
     *
     * @return the reference to the list of these planets
     */
    public HashMap<Integer, Planet> getRemainingPlanet() {
        return remainingPlanet;
    }

    public ArrayList<RocketColor> getRemainingRocketColor() {
        return remainingRocketColor;
    }

    public Boolean getSomeoneSaidStart() {
        return someoneSaidStart;
    }

    public Integer getCurrentTimerPosition() {
        return currentTimerPosition;
    }

    public Card getCurrentCard() {
        return currentCard;
    }

//*================================SETTERS AREA==================================*/
    /**
     * Sets the nickname of the player who is holding the first deck right now
     */
    public void setFirstDeckHolder(String firstDeckHolder) {
        this.firstDeckHolder = firstDeckHolder;
    }

    /**
     * Sets the nickname of the player who is holding the second deck right now
     */
    public void setSecondDeckHolder(String secondDeckHolder) {
        this.secondDeckHolder = secondDeckHolder;
    }

    /**
     * Sets the nickname of the player who is holding the third deck right now
     */
    public void setThirdDeckHolder(String thirdDeckHolder) {
        this.thirdDeckHolder = thirdDeckHolder;
    }

    /**
     * Sets the list of free planets
     */
    public void setRemainingPlanet(HashMap<Integer, Planet> remainingPlanet) {
        this.remainingPlanet = remainingPlanet;
    }

    public void setRemainingRocketColor(ArrayList<RocketColor> remainingRocketColor) {
        this.remainingRocketColor = remainingRocketColor;
    }

    public void setSomeoneSaidStart(Boolean someoneSaidStart) {
        this.someoneSaidStart = someoneSaidStart;
    }

    public void setCurrentTimerPosition(Integer currentTimerPosition) {
        this.currentTimerPosition = currentTimerPosition;
    }

    public void setCurrentCard(Card currentCard) {
        this.currentCard = currentCard;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public GameContextBean clone() {
        try {

            toDTO();

            GameContextBean clone = (GameContextBean) super.clone();

            clone.firstDeckHolder = this.firstDeckHolder;
            clone.secondDeckHolder = this.secondDeckHolder;
            clone.thirdDeckHolder = this.thirdDeckHolder;
            clone.someoneSaidStart = this.someoneSaidStart;
            clone.currentTimerPosition = this.currentTimerPosition;

            if (this.remainingPlanet != null) {
                clone.remainingPlanet = new HashMap<>(this.remainingPlanet);
            } else {
                clone.remainingPlanet = null;
            }

            if (this.currentCardDTO != null) {
                clone.currentCardDTO = this.currentCardDTO.clone();
            } else {
                clone.currentCardDTO = null;
            }

            if (this.remainingRocketColor != null) {
                clone.remainingRocketColor = new ArrayList<>(this.remainingRocketColor);
            } else {
                clone.remainingRocketColor = null;
            }

            return clone;
        } catch (CloneNotSupportedException e) {
            logger.error("Error during clone");
            throw new RuntimeException();
        }
    }

    @Override
    public void toDTO() {
        if (currentCard != null) {
            currentCardDTO = currentCard.getDTO();
        }
    }

    @Override
    public void toEntity() {
        if (currentCardDTO != null) {
            currentCard = currentCardDTO.getEntity();
        }
    }

}
