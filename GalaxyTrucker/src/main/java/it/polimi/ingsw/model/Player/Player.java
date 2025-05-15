package it.polimi.ingsw.model.Player;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Ship.*;
import it.polimi.ingsw.model.components.ShipComponent;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Player class
 *
 * @author Alessandro Palliccia
 */
@JsonIgnoreProperties(value = {"game", "isSuperUser"})
public class Player implements Serializable {
    private String nickname;
    private boolean playerIsOnline;
    private RocketColor rocketColor;
    private int credits;
    private boolean firstPlayer;
    private int playerPos;
    private Ship ship;
    private PlayerHand hand;
    private transient Game game;
    private boolean isSpectator;
    private boolean isSuperUser;
    private Lock lock;
    private String playerState;
    private ShipComponent lastPlacedComponent;
    private Planet planetChosen;
    private int crewMembersToBeRemoved;

    private boolean decidedToLand;

    //This is used to store goods that can be take from a planet or for other cards effects
    private ArrayList<Goods> temporaryGoods;
    private boolean hasLost;

    private int shotsCoordinate;
    private Direction shotsDirection;

    private ArrayList<Goods> mostValuableGoods;

    private int batteryToBeRemoved;

    private boolean acceptedReward;

    /**
     * Class constructor
     *
     * @param nickname the name of the player
     * @param game     reference to current game
     */
    public Player(String nickname, Game game) { //nickname is checked in the controller
        this.nickname = nickname;
        lock = new ReentrantLock();
        playerIsOnline = true;
        credits = 0;
        lastPlacedComponent = null;
        firstPlayer = false;
        playerPos = 0;
        this.game = game;
        isSpectator = false;
        ship = new Ship(this);
        hand = new PlayerHand(this);
    }

    /**
     * Default constructor
     */
    public Player() {
    }


    /**
     * Sets the game instance associated with the player.
     *
     * @param game the game instance to be associated with the player
     */
    public void setGame(Game game) {
        this.game = game;
    }

    /**
     * Retrieves the reference to the game associated with the player.
     *
     * @return the game instance associated with the player
     */

    public Game getGame() {
        return game;
    }

    /**
     * Determines whether the player is currently online.
     *
     * @return true if the player is online, false otherwise
     */
    public synchronized boolean isOnline() {
        if (playerIsOnline) return true;
        else return false;
    }

    /**
     * Updates the player's online status.
     *
     * @param playerIsOnline the new online status of the player; true if the player is online, false otherwise
     */
    public synchronized void setPlayerIsOnline(boolean playerIsOnline) {
        this.playerIsOnline = playerIsOnline;
    }

    /**
     * Getter of the player's name
     *
     * @return a copy of the player's nickname
     */
    public String getNickname() {
        return new String(nickname);
    }

    /**
     * @return if this is the first player on the flight track
     */
    public boolean isFirstPlayer() {
        if (firstPlayer) return true;
        else return false;
    }

    /**
     * Setter for setFirstPlayer attribute
     *
     * @param firstPlayer
     */
    public void setFirstPlayer(boolean firstPlayer) {
        this.firstPlayer = firstPlayer;
    }

    /**
     * @return the amount of credits of the player
     */
    public int getCredits() {
        return credits;
    }

    /**
     * Add credits passed in input to the current amount of credits
     *
     * @param credits the amount of credits to sum to the current amount
     */
    public void addCredits(int credits) {
        this.credits += credits;
        return;
    }

    /**
     * @param pos the position that I want to assign to the player
     */
    public void setPlayerPos(int pos) {
        this.playerPos = pos;
    }

    /**
     * @return the current position of the player in the flight track
     */
    public int getPlayerPos() {
        return playerPos;
    }

    /**
     * @return the reference to the ship of the player
     */
    public Ship getShip() {
        return ship;
    }


    /**
     * @return the hand of the player
     */
    public PlayerHand getPlayerHand() {
        return hand;
    }

    /**
     * Gets if the player is online
     *
     * @return the boolean value of the status of the player
     */
    public boolean getPlayerIsOnline() {
        return playerIsOnline;
    }

    /**
     * Gets the color of the rocket assigned to the player.
     *
     * @return the rocket color associated with the player
     */
    public RocketColor getRocketColor() {
        return rocketColor;
    }


    /**
     * Retrieves if this player is a spectator
     *
     * @return the value of isSpectator attribute
     */
    public boolean isSpectator() {
        return isSpectator;
    }

    /**
     * Sets if this player is a super user, a super user has the power to invoke routine systems in order to make game's flow
     * correct, and to prevent wrong and early updates to players in this session
     */
    public void setIsSuperUser(boolean isSuperUser) {
        this.isSuperUser = isSuperUser;
    }

    /**
     * Retrieves if the current player is the super user
     */
    public boolean isSuperUser() {
        return isSuperUser;
    }


    public void setRocketColor(RocketColor rocketColor) {
        this.rocketColor = rocketColor;
    }

    /**
     * Returns the necessary lock to allow ACID properties consistency of player actions
     */
    public Lock getLock() {
        return lock;
    }

    public String getPlayerState() {
        return playerState;
    }

    public void setPlayerState(String playerState) {
        this.playerState = playerState;
    }

    public ShipComponent getLastPlacedComponent() {
        return lastPlacedComponent;
    }


    /**
     * Updates the last placed ship component for the player. If the player already has
     * a previously placed component, it marks that component as soldered before updating it.
     *
     * @param lastPlacedComponent the new ship component to be set as the last placed component
     */
    public void setLastPlacedComponent(ShipComponent lastPlacedComponent) {
        if (this.lastPlacedComponent != null) {
            this.lastPlacedComponent.setIsSoldered(true);
        }
        this.lastPlacedComponent = lastPlacedComponent;
    }

    /**
     * Marks the last placed ship component by the player as soldered, if it exists.
     * This method checks if the lastPlacedComponent is not null and, if so,
     * sets its "isSoldered" attribute to true to indicate that the component
     * has been soldered.
     */
    public synchronized void solderLastPlacedComponent() {
        if (lastPlacedComponent != null) {
            lastPlacedComponent.setIsSoldered(true);
        }
    }

    public Planet getChosenPlanet() {
        return planetChosen;
    }

    public void setPlanetChosen(Planet planetChosen) {
        this.planetChosen = planetChosen;
    }

    public void setShip(Ship ship) {
        this.ship = ship;
    }

    public boolean hasLost() {
        return hasLost;
    }

    public void setHasLost(boolean hasLost) {
        this.hasLost = hasLost;
    }

    /**
     * Updates the temporary goods associated with the player.
     * These goods remain in this temporary storage until the player decides how to arrange them
     * in the available cargo bays or until they are lost due to insufficient storage capacity.
     *
     * @param temporaryGoods the list of goods to be temporarily assigned to the player
     */
    public void setTemporaryGoods(ArrayList<Goods> temporaryGoods) {
        this.temporaryGoods = temporaryGoods;
    }

    /**
     * Retrieves the list of temporary goods associated with the player.
     * Temporary goods are items that the player has not yet placed
     * in their available storage or allocated within their spaceship.
     *
     * @return the list of temporary goods associated with the player
     */
    public ArrayList<Goods> getTemporaryGoods() {
        return temporaryGoods;
    }

    /**
     * Retrieves the shot coordinate, from planets or enemies shots.
     *
     * @return the coordinate (x or y) not the couple.
     */
    public int getShotsCoordinate() {
        return shotsCoordinate;

    }

    /**
     * Sets the coordinate (x or y) representing shot position(planet or enemies shots).
     *
     * @param shotsCoordinate the shot coordinate to be assigned
     */
    public void setShotsCoordinate(int shotsCoordinate) {
        this.shotsCoordinate = shotsCoordinate;
    }

    /**
     * Retrieves the direction of the shot.
     *
     * @return the direction of the shots, represented by a value of the Direction enum
     */
    public Direction getShotsDirection() {
        return shotsDirection;
    }

    /**
     * Updates the direction of the shots associated with the player.
     *
     * @param shotsDirection the direction of the shots, represented by a value of the Direction enum
     */
    public void setShotsDirection(Direction shotsDirection) {
        this.shotsDirection = shotsDirection;
    }

    /**
     * Retrieves the number of remaining crew members to be removed as a penalty for the player.
     * @return the number of crew members to be removed
     */
    public int getCrewMembersToBeRemoved() {
        return crewMembersToBeRemoved;
    }

    /**
     * Sets the number of crew members to be removed for the player due to a penalty.
     * @param crewMembersToBeRemoved the number of crew members to be removed
     */
    public void setCrewMembersToBeRemoved(int crewMembersToBeRemoved) {
        this.crewMembersToBeRemoved = crewMembersToBeRemoved;
    }

    /**
     * Determines whether the player has decided to land.
     * @return true if the player has decided to land, false otherwise
     */
    public boolean decidedToLand() {
        return decidedToLand;
    }

    /**
     * Updates the status indicating whether the player has decided to land.
     * @param decidedToLand the new status; true if the player has decided to land, false otherwise
     */
    public void setDecidedToLand(boolean decidedToLand) {
        this.decidedToLand = decidedToLand;
    }

    /**
     * Retrieves the list of the most valuable goods associated with the player.
     * @return an ArrayList of Goods that represents the most valuable goods of the player
     */
    public ArrayList<Goods> getMostValuableGoods() {
        return mostValuableGoods;
    }

    public void setMostValuableGoods(ArrayList<Goods> mostValuableGoods) {
        this.mostValuableGoods = mostValuableGoods;
    }

    /**
     * Retrieves the number of batteries that need to be removed for the player.
     * @return the number of batteries to be removed
     */
    public int getBatteryToBeRemoved() {
        return batteryToBeRemoved;
    }

    /**
     * Sets the number of batteries to be removed for the player. This value
     * is updated to reflect a penalty or reduction in the player's battery count.
     * @param batteryToBeRemoved the number of batteries to be removed
     */
    public void setBatteryToBeRemoved(int batteryToBeRemoved) {
        this.batteryToBeRemoved = batteryToBeRemoved;
    }

    /**
     * Determines whether the player has accepted a reward, this is used in Enemies cards
     * @return true if the player has accepted the reward, false otherwise.
     */
    public boolean acceptedReward() {
        return acceptedReward;
    }

    /**
     * Updates the player's status regarding whether they have accepted a reward.
     * @param acceptedReward the new status indicating if the player has accepted the reward;
     *
     */
    public void setAcceptedReward(boolean acceptedReward) {
        this.acceptedReward = acceptedReward;
    }


}
