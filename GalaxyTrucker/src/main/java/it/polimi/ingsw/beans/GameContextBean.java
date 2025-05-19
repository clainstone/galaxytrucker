package it.polimi.ingsw.beans;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.Player.RocketColor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
/*
Ogni volta che si passa ad una carta successiva (o passo dalla fase di costruzione a quella delle carte),
 il gameContextBean viene inizializzato con tutti valori null, é tipo una cache
 */

/**
 * A class used to store temporary attributes to keep track of the status of Card when has been drawn.
 * Every time that the game skip to the next phase or when a new Card is drawn, an object of this class lose his relevance
 * and a new one need to be initialized.
 */
@JsonIgnoreProperties("logger")
public class GameContextBean implements Serializable, Cloneable {

    private static transient Logger logger = LogManager.getLogger(GameContextBean.class);
    private String firstDeckHolder;
    private String secondDeckHolder;
    private String thirdDeckHolder;
    private HashMap<Integer, Planet> remainingPlanet;
    private Boolean isAbandonedShipTaken;
    private Boolean isAbandonedStationTaken;
    private Meteor currentMeteor;
    private Integer currentCombatZonePenalty;
    private String currentAttackedPlayer;
    private CannonFire currentCannonFire;
    private ArrayList<RocketColor> remainingRocketColor;
    private Boolean someoneSaidStart;
    private Integer currentTimerPosition;
    private Card currentCard;
    private CardDTO currentCardDTO;
    private Criterion currentCriterion;


    public GameContextBean() {
    }


    @Override
    public synchronized GameContextBean clone() {
        try {
            toDTO();

            GameContextBean clone = (GameContextBean) super.clone();

            clone.firstDeckHolder = this.firstDeckHolder;
            clone.secondDeckHolder = this.secondDeckHolder;
            clone.thirdDeckHolder = this.thirdDeckHolder;
            clone.isAbandonedShipTaken = this.isAbandonedShipTaken;
            clone.isAbandonedStationTaken = this.isAbandonedStationTaken;
            clone.currentMeteor = this.currentMeteor;
            clone.currentCombatZonePenalty = this.currentCombatZonePenalty;
            clone.currentAttackedPlayer = this.currentAttackedPlayer;
            clone.currentCannonFire = this.currentCannonFire;
            clone.someoneSaidStart = this.someoneSaidStart;
            clone.currentTimerPosition = this.currentTimerPosition;
            clone.currentCriterion = this.currentCriterion;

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


    public synchronized void toDTO() {
        if (currentCard != null) {
            currentCardDTO = currentCard.toDTO();
        }
    }

    public void toEntity() {
        if (currentCardDTO != null) {
            currentCard = currentCardDTO.toEntity();
        }
    }


    /**
     * Retrieves the nickname of the player who is holding the first deck right now
     */
    public String getFirstDeckHolder() {
        return firstDeckHolder;
    }

    /**
     * Sets the nickname of the player who is holding the first deck right now
     */
    public void setFirstDeckHolder(String firstDeckHolder) {
        this.firstDeckHolder = firstDeckHolder;
    }

    /**
     * Retrieves the nickname of the player who is holding the second deck right now
     */
    public String getSecondDeckHolder() {
        return secondDeckHolder;
    }

    /**
     * Sets the nickname of the player who is holding the second deck right now
     */
    public void setSecondDeckHolder(String secondDeckHolder) {
        this.secondDeckHolder = secondDeckHolder;
    }

    /**
     * Retrieves the nickname of the player who is holding the third deck right now
     */
    public String getThirdDeckHolder() {
        return thirdDeckHolder;
    }

    /**
     * Sets the nickname of the player who is holding the third deck right now
     */
    public void setThirdDeckHolder(String thirdDeckHolder) {
        this.thirdDeckHolder = thirdDeckHolder;
    }


    /**
     * Gets the list of free planets during planet Card activation. A planet is free if nobody has chosen it
     *
     * @return the reference to the list of these planets
     */
    public HashMap<Integer, Planet> getRemainingPlanet() {
        return remainingPlanet;
    }

    /**
     * Sets the list of free planets
     */
    public void setRemainingPlanet(HashMap<Integer, Planet> remainingPlanet) {
        this.remainingPlanet = remainingPlanet;
    }

    /**
     * Retrieves if the abandoned ship has been taken by another player
     */
    public Boolean getIsAbandonedShipTaken() {
        return isAbandonedShipTaken;
    }

    /**
     * Sets if the abandoned ship has been taken by another player
     */
    public void setIsAbandonedShipTaken(Boolean isAbandonedShipTaken) {
        this.isAbandonedShipTaken = isAbandonedShipTaken;
    }

    /**
     * Retrieves if the abandoned station has been taken by another player
     */
    public Boolean getIsAbandonedStationTaken() {
        return isAbandonedStationTaken;
    }

    /**
     * Sets if the abandoned station has been taken by another player
     */
    public void setIsAbandonedStationTaken(Boolean isAbandonedStationTaken) {
        this.isAbandonedStationTaken = isAbandonedStationTaken;
    }

    /**
     * Retrieves the reference to the current meteor that is attacking players
     */
    public Meteor getCurrentMeteor() {
        return currentMeteor;
    }

    /**
     * Sets the current meteor that is going to attack players
     */
    public void setCurrentMeteor(Meteor currentMeteor) {
        this.currentMeteor = currentMeteor;
    }

    /**
     * Retrieves the current penalty that is being analyzed during CombatZoneCard's logic
     */
    public Integer getCurrentCombatZonePenalty() {
        return currentCombatZonePenalty;
    }

    /**
     * Sets the current penalty that is going to be analyzed
     */
    public void setCurrentCombatZonePenalty(Integer currentCombatZonePenalty) {
        this.currentCombatZonePenalty = currentCombatZonePenalty;
    }

    /**
     * Retrieves the nickname of the player that is going to be attacked by an enemy. This attribute is set every time is being processed
     * an enemy Card, like Smugglers, Pirates and Slavers
     */
    public String getCurrentAttackedPlayer() {
        return currentAttackedPlayer;
    }

    /**
     * Sets the nickname of the player that is going to be attacked by an enemy. This attribute is set every time is being processed
     * an enemy Card, like Smugglers, Pirates and Slavers
     */
    public void setCurrentAttackedPlayer(String currentAttackedPlayer) {
        this.currentAttackedPlayer = currentAttackedPlayer;
    }

    /**
     * Gets the current CannonFire object that is going to hit players.
     */
    public CannonFire getCurrentCannonFire() {
        return currentCannonFire;
    }

    /**
     * Sets the CannonFire object that is going to hit players
     */
    public void setCurrentCannonFire(CannonFire currentCannonFire) {
        this.currentCannonFire = currentCannonFire;
    }


    public ArrayList<RocketColor> getRemainingRocketColor() {
        return remainingRocketColor;
    }

    public void setRemainingRocketColor(ArrayList<RocketColor> remainingRocketColor) {
        this.remainingRocketColor = remainingRocketColor;
    }

    public Boolean getSomeoneSaidStart() {
        return someoneSaidStart;
    }

    public void setSomeoneSaidStart(Boolean someoneSaidStart) {
        this.someoneSaidStart = someoneSaidStart;
    }

    public Integer getCurrentTimerPosition() {
        return currentTimerPosition;
    }

    public void setCurrentTimerPosition(Integer currentTimerPosition) {
        this.currentTimerPosition = currentTimerPosition;
    }

    public Card getCurrentCard() {
        return currentCard;
    }

    public void setCurrentCard(Card currentCard) {
        this.currentCard = currentCard;
    }

    /**
     * Retrieves the current Criterion being applied in the game context.
     *
     * @return the current Criterion, which represents a specific attribute in the game like CREW, FIREPOWER, or ENGINEPOWER
     */
    public Criterion getCurrentCriterion() {
        return currentCriterion;
    }

    /**
     * Sets the current Criterion being applied in the game context.
     *
     * @param currentCriterion the Criterion to set, which represents a specific
     *                         attribute in the game like CREW, FIREPOWER, or ENGINEPOWER
     */
    public void setCurrentCriterion(Criterion currentCriterion) {
        this.currentCriterion = currentCriterion;
    }
}
