package it.polimi.ingsw.model.Player;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.dto.dto.Player.PlayerHandDTO;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Ship.*;
import it.polimi.ingsw.model.components.ShipComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Player class
 * @author Alessandro Palliccia
 */
@JsonIgnoreProperties({"playerHand, playerIsOnline"})
public class Player implements Serializable, Cloneable {
    private static final Logger logger = LogManager.getLogger(Player.class);

    private final Lock PLAYER_LOCK = new ReentrantLock();

    private Ship ship;
    private transient PlayerHand hand;

    private PlayerHandDTO playerHandDTO;

    private ShipComponent lastPlacedComponent;
    private Planet planetChosen;
    private Direction shotsDirection;
    private RocketColor rocketColor;
    private ArrayList<Goods> temporaryGoods;

    private ArrayList<Goods> mostValuableGoods;
    private String nickname;

    private int credits;
    private int crewMembersToBeRemoved;
    private int shotsCoordinate;
    private int batteryToBeRemoved;

    private boolean playerIsOnline;
    private boolean decidedToLand;
    private boolean hasLost;
    private boolean acceptedReward;


    /**
     * Constructs a new Player instance with the specified nickname and game type.
     *
     * @param nickname    the nickname of the player
     * @param isTrialGame a boolean value indicating whether the game is a trial game
     */
    public Player(String nickname, boolean isTrialGame) {
        this.nickname = nickname;
        playerIsOnline = true;
        credits = 0;
        lastPlacedComponent = null;
        ship = new Ship(PLAYER_LOCK, isTrialGame);
        hand = new PlayerHand(PLAYER_LOCK);
    }

    /**
     * Default constructor
     */
    public Player() {
    }

    public Player clone() {
        synchronized (PLAYER_LOCK) {
            try {
                toDTO();

                Player clone = (Player) super.clone();
                clone.ship = this.ship != null ? this.ship.clone() : null;
                clone.lastPlacedComponent = this.lastPlacedComponent != null ? this.lastPlacedComponent.clone() : null;

                clone.nickname = this.nickname;
                clone.playerIsOnline = this.playerIsOnline;
                clone.credits = this.credits;
                clone.hasLost = this.hasLost;

                clone.playerHandDTO = this.playerHandDTO != null ? this.playerHandDTO.clone() : null;

                clone.decidedToLand = this.decidedToLand;
                clone.acceptedReward = this.acceptedReward;
                clone.planetChosen = this.planetChosen;

                clone.shotsDirection = this.shotsDirection;
                clone.shotsCoordinate = this.shotsCoordinate;
                clone.rocketColor = this.rocketColor;

                clone.batteryToBeRemoved = this.batteryToBeRemoved;
                clone.crewMembersToBeRemoved = this.crewMembersToBeRemoved;

                clone.temporaryGoods = this.temporaryGoods != null ? new ArrayList<>(this.temporaryGoods) : null;
                clone.mostValuableGoods = this.mostValuableGoods != null ? new ArrayList<>(this.mostValuableGoods) : null;

                return clone;

            } catch (CloneNotSupportedException e) {
                logger.error("Clone not supported", e);
                throw new RuntimeException("Failed to clone Player", e);
            }
        }
    }


    /**
     * Converts the Player's internal state to a Data Transfer Object (DTO) format.
     * This method transforms the ship and player hand into their respective DTO representations,
     * preparing them for serialization.
     */
    public void toDTO(){
        synchronized (PLAYER_LOCK) {
            ship.toDTO();
            playerHandDTO = hand.toDTO();
        }
    }

    /**
     * Converts the stored DTO format back to the entity objects.
     * This method reconstructs the ship and player hand from their DTO representations,
     * restoring the transient fields after deserialization.
     */
    public void toEntity(){
        ship.toEntity();
        hand = playerHandDTO.toEntity();
    }

    /**
     * Determines whether the player is currently online.
     *
     * @return true if the player is online, false otherwise
     */
    public boolean isOnline() {
        synchronized (PLAYER_LOCK) {
            return playerIsOnline;
        }
    }

    /**
     * Updates the player's online status.
     *
     * @param playerIsOnline the new online status of the player; true if the player is online, false otherwise
     */
    public synchronized void setPlayerIsOnline(boolean playerIsOnline) {
        synchronized (PLAYER_LOCK) {
            this.playerIsOnline = playerIsOnline;
        }
    }

    /**
     * Getter of the player's name
     *
     * @return a copy of the player's nickname
     */
    public String getNickname() {
        return nickname;
    }


    /**
     * @return the number of credits of the player
     */
    public int getCredits() {
        synchronized (PLAYER_LOCK) {
            return credits;
        }
    }

    /**
     * Add credits passed in input to the current amount of credits
     *
     * @param credits the amount of credits to sum to the current amount
     */
    public void addCredits(int credits) {
        synchronized (PLAYER_LOCK) {
            this.credits += credits;
        }
    }


    /**
     * @return the reference to the ship of the player
     */
    public Ship getShip() {
        return ship;
    }

    /**
     * Updates the player's ship to the specified ship instance.
     *
     * @param ship the instance of the Ship class to associate with the player
     */
    public void setShip(Ship ship) {
        this.ship = ship;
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
        synchronized (PLAYER_LOCK) {
            return playerIsOnline;
        }
    }

    /**
     * Gets the color of the rocket assigned to the player.
     *
     * @return the rocket color associated with the player
     */
    public RocketColor getRocketColor() {
        synchronized (PLAYER_LOCK) {
            return rocketColor;
        }
    }


    public void setRocketColor(RocketColor rocketColor) {
        synchronized (PLAYER_LOCK) {
            this.rocketColor = rocketColor;
        }
    }


    public ShipComponent getLastPlacedComponent() {
        synchronized (PLAYER_LOCK) {
            return lastPlacedComponent;
        }
    }


    /**
     * Updates the last placed ship component for the player. If the player already has
     * a previously placed component, it marks that component as soldered before updating it.
     *
     * @param lastPlacedComponent the new ship component to be set as the last placed component
     */
    public void setLastPlacedComponent(ShipComponent lastPlacedComponent) {
        synchronized (PLAYER_LOCK) {
            if (this.lastPlacedComponent != null) {
                this.lastPlacedComponent.setIsSoldered(true);
            }
            this.lastPlacedComponent = lastPlacedComponent;
        }
    }

    /**
     * Marks the last placed ship component by the player as soldered, if it exists.
     * This method checks if the lastPlacedComponent is not null and, if so,
     * sets its "isSoldered" attribute to true to indicate that the component
     * has been soldered.
     */
    public synchronized void solderLastPlacedComponent() {
        synchronized (PLAYER_LOCK) {
            if (lastPlacedComponent != null) {
                lastPlacedComponent.setIsSoldered(true);
            }
        }
    }

    /**
     * Retrieves the planet currently chosen by the player.
     *
     * @return the planet selected by the player, represented as an instance of the Planet class
     */
    public Planet getChosenPlanet() {
        synchronized (PLAYER_LOCK) {
            return planetChosen;
        }
    }

    /**
     * Updates the planet that the player has currently chosen.
     *
     * @param planetChosen the Planet instance representing the player's chosen planet
     */
    public void setPlanetChosen(Planet planetChosen) {
        synchronized (PLAYER_LOCK) {
            this.planetChosen = planetChosen;
        }
    }


    /**
     * Determines whether the player has lost the game, so it will be defeated asap by the turn handler.
     *
     * @return true if the player has lost, false otherwise
     */
    public boolean hasLost() {
        synchronized (PLAYER_LOCK) {
            return hasLost;
        }
    }

    /**
     * Updates the player's status indicating whether they have lost the game.
     * If set to true, the player has to be defeated.
     *
     * @param hasLost a boolean value indicating the loss status of the player;
     */
    public void setHasLost(boolean hasLost) {
        synchronized (PLAYER_LOCK) {
            this.hasLost = hasLost;
        }
    }

    /**
     * Updates the temporary goods associated with the player.
     * These goods remain in this temporary storage until the player decides how to arrange them
     * in the available cargo bays or until they are lost due to insufficient storage capacity.
     *
     * @param temporaryGoods the list of goods to be temporarily assigned to the player
     */
    public void setTemporaryGoods(ArrayList<Goods> temporaryGoods) {
        synchronized (PLAYER_LOCK) {
            this.temporaryGoods = temporaryGoods;
        }
    }

    /**
     * Retrieves the list of temporary goods associated with the player.
     * Temporary goods are items that the player has not yet placed
     * in their available storage or allocated within their ship.
     *
     * @return the list of temporary goods associated with the player
     */
    public ArrayList<Goods> getTemporaryGoods() {
        synchronized (PLAYER_LOCK) {
            return temporaryGoods;
        }
    }

    /**
     * Retrieves the shot coordinate, from enemies shots.
     *
     * @return the coordinate (x or y) not the couple.
     */
    public int getShotsCoordinate() {
        synchronized (PLAYER_LOCK) {
            return shotsCoordinate;
        }

    }

    /**
     * Sets the coordinate (x or y) representing shot position(enemies shots).
     *
     * @param shotsCoordinate the shot coordinate to be assigned
     */
    public void setShotsCoordinate(int shotsCoordinate) {
        synchronized (PLAYER_LOCK) {
            this.shotsCoordinate = shotsCoordinate;
        }
    }

    /**
     * Retrieves the direction of the shot.
     *
     * @return the direction of the shots, represented by a value of the Direction enum
     */
    public Direction getShotsDirection() {
        synchronized (PLAYER_LOCK) {
            return shotsDirection;
        }
    }

    /**
     * Updates the direction of the shots associated with the player.
     *
     * @param shotsDirection the direction of the shots, represented by a value of the Direction enum
     */
    public void setShotsDirection(Direction shotsDirection) {
        synchronized (PLAYER_LOCK) {
            this.shotsDirection = shotsDirection;
        }
    }

    /**
     * Retrieves the number of remaining crew members to be removed as a penalty for the player.
     *
     * @return the number of crew members to be removed
     */
    public int getCrewMembersToBeRemoved() {
        synchronized (PLAYER_LOCK) {
            return crewMembersToBeRemoved;
        }
    }

    /**
     * Sets the number of crew members to be removed for the player due to a penalty.
     *
     * @param crewMembersToBeRemoved the number of crew members to be removed
     */
    public void setCrewMembersToBeRemoved(int crewMembersToBeRemoved) {
        synchronized (PLAYER_LOCK) {
            this.crewMembersToBeRemoved = crewMembersToBeRemoved;
        }
    }

    /**
     * Determines whether the player has decided to land.
     *
     * @return true if the player has decided to land, false otherwise
     */
    public boolean getDecidedToLand() {
        synchronized (PLAYER_LOCK) {
            return decidedToLand;
        }
    }

    /**
     * Updates the status indicating whether the player has decided to land.
     *
     * @param decidedToLand the new status; true if the player has decided to land, false otherwise
     */
    public void setDecidedToLand(boolean decidedToLand) {
        synchronized (PLAYER_LOCK) {
            this.decidedToLand = decidedToLand;
        }
    }

    /**
     * Retrieves the list of the most valuable goods associated with the player.
     *
     * @return an ArrayList of Goods that represents the most valuable goods of the player
     */
    public ArrayList<Goods> getMostValuableGoods() {
        synchronized (PLAYER_LOCK) {
            return mostValuableGoods;
        }
    }

    public void setMostValuableGoods(ArrayList<Goods> mostValuableGoods) {
        synchronized (PLAYER_LOCK) {
            this.mostValuableGoods = mostValuableGoods;
        }
    }

    /**
     * Retrieves the number of batteries that need to be removed for the player.
     *
     * @return the number of batteries to be removed
     */
    public int getBatteryToBeRemoved() {
        synchronized (PLAYER_LOCK) {
            return batteryToBeRemoved;
        }
    }

    /**
     * Sets the number of batteries to be removed for the player. This value
     * is updated to reflect a penalty or reduction in the player's battery count.
     *
     * @param batteryToBeRemoved the number of batteries to be removed
     */
    public void setBatteryToBeRemoved(int batteryToBeRemoved) {
        synchronized (PLAYER_LOCK) {
            this.batteryToBeRemoved = batteryToBeRemoved;
        }
    }

    /**
     * Determines whether the player has accepted a reward, this is used in Enemies cardsLevelTwo
     *
     * @return true if the player has accepted the reward, false otherwise.
     */
    public boolean getAcceptedReward() {
        synchronized (PLAYER_LOCK) {
            return acceptedReward;
        }
    }

    /**
     * Updates the player's status regarding whether they have accepted a reward.
     *
     * @param acceptedReward the new status indicating if the player has accepted the reward;
     */
    public void setAcceptedReward(boolean acceptedReward) {
        synchronized (PLAYER_LOCK) {
            this.acceptedReward = acceptedReward;
        }
    }

    /**
     * Retrieves the player lock associated with this class
     * @return the object used as a lock for synchronization
     */
    public Lock getLock(){
        return PLAYER_LOCK;
    }







}
