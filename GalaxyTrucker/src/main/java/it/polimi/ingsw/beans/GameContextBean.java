package it.polimi.ingsw.beans;

import it.polimi.ingsw.model.Card.CannonFire;
import it.polimi.ingsw.model.Card.Meteor;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.Player.RocketColor;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
/*
Ogni volta che si passa ad una carta successiva (o passo dalla fase di costruzione a quella delle carte),
 il gameContexBean viene inizializzato con tutti valori null, é tipo una cache
 */

/**
 * A class used to store temporary attributes to keep track of the status of card when has been drawn.
 * Every time that the game skip to the next phase or when a new card is drawn, an object of this class lose his relevance
 * and a new one need to be initialized.
 */
public class GameContextBean {
    private String firstDeckHolder;
    private String secondDeckHolder;
    private String thirdDeckHolder;
    private HashMap<Integer, Planet> remainingPlanet;
    private Map<String, Planet> planetChoice;
    private Boolean isAbandonedShipTaken;
    private Boolean isAbandonedStationTaken;
    private Meteor currentMeteor;
    private Integer currentCombatZonePenalty;
    private String currentAttackedPlayer;
    private CannonFire currentCannonFire;
    private ArrayList<RocketColor> remainingRocketColor;
    private Boolean someoneSaidStart;
    private Integer currentTimerPosition;
    private Map<String, ShipComponent> lastPlacedComponentsByPlayers;


    public GameContextBean() {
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
     * Gets the list of free planets during planet card activation. A planet is free if nobody has chosen it
     * @return the reference to the list of these planets
     */
    public HashMap<Integer, Planet> getRemainingPlanet() {
        return remainingPlanet;
    }

    /**
     * Sets the list of free planets
     */
    public void setRemainingPlanet(HashMap<Integer,Planet> remainingPlanet) {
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
     *Retrieves the nickname of the player that is going to be attacked by an enemy. This attribute is set every time is being processed
     * an enemy card, like Smugglers, Pirates and Slavers
     */
    public String getCurrentAttackedPlayer() {
        return currentAttackedPlayer;
    }
    /**
     *Sets the nickname of the player that is going to be attacked by an enemy. This attribute is set every time is being processed
     * an enemy card, like Smugglers, Pirates and Slavers
     */
    public void setCurrentAttackedPlayer(String currentAttackedPlayer) {
        this.currentAttackedPlayer = currentAttackedPlayer;
    }

    /**
     *Gets the current CannonFire object that is going to hit players.
     */
    public CannonFire getCurrentCannonFire() {
        return currentCannonFire;
    }

    /**
     *Sets the CannonFire object that is going to hit players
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

    public void addLastPlacedComponent(String playerNick, ShipComponent component) {
        if(lastPlacedComponentsByPlayers == null){
            lastPlacedComponentsByPlayers = new HashMap<>();
            lastPlacedComponentsByPlayers.put(playerNick, component);
            return;
        }
        lastPlacedComponentsByPlayers.put(playerNick, component);
    }


    public ShipComponent getLastPlacedComponentByAPlayer(String playerNick) {
        return lastPlacedComponentsByPlayers.get(playerNick);
    }

    /**
     * Represents a player's choice of planet. The key of the set map is the nickname of the player
     */
    public void setPlanetChoice(Map<String, Planet> planetChoice) {
        this.planetChoice = planetChoice;
    }

}
