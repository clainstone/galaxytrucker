package it.polimi.ingsw.model.Player;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.dto.dto.Player.PlayerHandDTO;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.DtoStateConvertible;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.MyLock;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * Player class
 *
 * @author Alessandro Palliccia
 */
@JsonIgnoreProperties({"playerHand", "playerIsOnline"})
public class Player implements Serializable, DtoTransformingCloneable, DtoStateConvertible {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(Player.class);

    private final MyLock lock = new MyLock();

    private Ship ship;

    private transient PlayerHand playerHand;
    private PlayerHandDTO playerHandDTO;

    private ShipComponent lastPlacedComponent;
    private Planet chosenPlanet;
    private Direction shotsDirection;
    private RocketColor rocketColor;

    /**
     * Used to store goods to be loaded
     */
    private ArrayList<Goods> goodsToLoad;

    /**
     * Used to store most valuable goods (truncated to the number of goods to remove, indicated in the card)
     * to be removed
     */
    private ArrayList<Goods> mostValuableGoods;
    private String nickname;

    private int credits;
    private int crewMembersToBeRemoved;
    private int shotsCoordinate;
    private int batteryToBeRemoved;

    private transient boolean playerIsOnline;
    private boolean decidedToLand;
    private boolean hasLost;
    private boolean acceptedReward;

    private ScoreBoard scoreBoard;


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
        ship = new Ship(lock, isTrialGame);
        scoreBoard = new ScoreBoard(lock);
        playerHand = new PlayerHand(lock);
    }

    /**
     * Default constructor
     */
    public Player() {

    }

    @Override
    public Player clone() {
        synchronized (lock) {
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
                clone.chosenPlanet = this.chosenPlanet;

                clone.shotsDirection = this.shotsDirection;
                clone.shotsCoordinate = this.shotsCoordinate;
                clone.rocketColor = this.rocketColor;

                clone.batteryToBeRemoved = this.batteryToBeRemoved;
                clone.crewMembersToBeRemoved = this.crewMembersToBeRemoved;

                clone.goodsToLoad = this.goodsToLoad != null ? new ArrayList<>(this.goodsToLoad) : null;
                clone.mostValuableGoods = this.mostValuableGoods != null ? new ArrayList<>(this.mostValuableGoods) : null;

                clone.scoreBoard = this.scoreBoard!=null ? this.scoreBoard.clone() : null;

                return clone;

            } catch (CloneNotSupportedException e) {
                logger.error("Clone not supported", e);
                throw new RuntimeException("Failed to clone Player", e);
            }
        }
    }


    @Override
    public void toDTO() {
        synchronized (lock) {
            playerHandDTO = playerHand.getDTO();
            logger.debug("Converted player hand to DTO: " + playerHandDTO);
        }
    }

    @Override
    public void toEntity() {
        ship.toEntity();
        playerHand = playerHandDTO.getEntity();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return nickname.equals(player.nickname);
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
        synchronized (lock) {
            return credits;
        }
    }

    /**
     * Add credits passed in input to the current amount of credits
     *
     * @param credits the amount of credits to sum to the current amount
     */
    public void addCredits(int credits) {
        synchronized (lock) {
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
        return playerHand;
    }

    /**
     * Gets if the player is online
     *
     * @return the boolean value of the status of the player
     */
    public boolean getPlayerIsOnline() {
        synchronized (lock) {
            return playerIsOnline;
        }
    }

    /**
     * Updates the player's online status.
     *
     * @param playerIsOnline the new online status of the player; true if the player is online, false otherwise
     */
    public synchronized void setPlayerIsOnline(boolean playerIsOnline) {
        synchronized (lock) {
            this.playerIsOnline = playerIsOnline;
        }
    }

    /**
     * Gets the color of the rocket assigned to the player.
     *
     * @return the rocket color associated with the player
     */
    public RocketColor getRocketColor() {
        synchronized (lock) {
            return rocketColor;
        }
    }


    public void setRocketColor(RocketColor rocketColor) {
        synchronized (lock) {
            this.rocketColor = rocketColor;
        }
    }


    public ShipComponent getLastPlacedComponent() {
        synchronized (lock) {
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
        synchronized (lock) {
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
        synchronized (lock) {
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
        synchronized (lock) {
            return chosenPlanet;
        }
    }

    /**
     * Updates the planet that the player has currently chosen.
     *
     * @param chosenPlanet the Planet instance representing the player's chosen planet
     */
    public void setChosenPlanet(Planet chosenPlanet) {
        synchronized (lock) {
            this.chosenPlanet = chosenPlanet;
        }
    }


    /**
     * Determines whether the player has lost the game, so it will be defeated asap by the turn handler.
     *
     * @return true if the player has lost, false otherwise
     */
    public boolean hasLost() {
        synchronized (lock) {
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
        synchronized (lock) {
            this.hasLost = hasLost;
        }
    }

    /**
     * Retrieves the list of temporary goods associated with the player.
     * Temporary goods are items that the player has not yet placed
     * in their available storage or allocated within their ship.
     *
     * @return the list of temporary goods associated with the player
     */
    public ArrayList<Goods> getGoodsToLoad() {
        synchronized (lock) {
            return goodsToLoad;
        }
    }

    /**
     * Updates goods that the player can load associated
     * These goods remain in this temporary storage until the player decides how to arrange them
     * in the available cargo bays or until they are lost due to insufficient storage capacity.
     *
     * @param goodsToLoad the list of goods to be temporarily assigned to the player
     */
    public void setGoodsToLoad(ArrayList<Goods> goodsToLoad) {
        synchronized (lock) {
            this.goodsToLoad = goodsToLoad;
        }
    }

    /**
     * Retrieves the shot coordinate, from enemies shots.
     *
     * @return the coordinate (x or y) not the couple.
     */
    public int getShotsCoordinate() {
        synchronized (lock) {
            return shotsCoordinate;
        }

    }

    /**
     * Sets the coordinate (x or y) representing shot position(enemies shots).
     *
     * @param shotsCoordinate the shot coordinate to be assigned
     */
    public void setShotsCoordinate(int shotsCoordinate) {
        synchronized (lock) {
            this.shotsCoordinate = shotsCoordinate;
        }
    }

    /**
     * Retrieves the direction of the shot.
     *
     * @return the direction of the shots, represented by a value of the Direction enum
     */
    public Direction getShotsDirection() {
        synchronized (lock) {
            return shotsDirection;
        }
    }

    /**
     * Updates the direction of the shots associated with the player.
     *
     * @param shotsDirection the direction of the shots, represented by a value of the Direction enum
     */
    public void setShotsDirection(Direction shotsDirection) {
        synchronized (lock) {
            this.shotsDirection = shotsDirection;
        }
    }

    /**
     * Retrieves the number of remaining crew members to be removed as a penalty for the player.
     *
     * @return the number of crew members to be removed
     */
    public int getCrewMembersToBeRemoved() {
        synchronized (lock) {
            return crewMembersToBeRemoved;
        }
    }

    /**
     * Sets the number of crew members to be removed for the player due to a penalty.
     *
     * @param crewMembersToBeRemoved the number of crew members to be removed
     */
    public void setCrewMembersToBeRemoved(int crewMembersToBeRemoved) {
        synchronized (lock) {
            this.crewMembersToBeRemoved = crewMembersToBeRemoved;
        }
    }

    /**
     * Determines whether the player has decided to land.
     *
     * @return true if the player has decided to land, false otherwise
     */
    public boolean getDecidedToLand() {
        synchronized (lock) {
            return decidedToLand;
        }
    }

    /**
     * Updates the status indicating whether the player has decided to land.
     *
     * @param decidedToLand the new status; true if the player has decided to land, false otherwise
     */
    public void setDecidedToLand(boolean decidedToLand) {
        synchronized (lock) {
            this.decidedToLand = decidedToLand;
        }
    }

    /**
     * Retrieves the list of the most valuable goods associated with the player.
     *
     * @return an ArrayList of Goods that represents the most valuable goods of the player
     */
    public ArrayList<Goods> getMostValuableGoods() {
        synchronized (lock) {
           if(mostValuableGoods!=null) return new ArrayList<>(mostValuableGoods);
           else return null;
        }
    }

    public void setMostValuableGoods(ArrayList<Goods> mostValuableGoods) {
        synchronized (lock) {
            this.mostValuableGoods = mostValuableGoods;
        }
    }

    /**
     * Retrieves the number of batteries that need to be removed for the player.
     *
     * @return the number of batteries to be removed
     */
    public int getBatteryToBeRemoved() {
        synchronized (lock) {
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
        synchronized (lock) {
            this.batteryToBeRemoved = batteryToBeRemoved;
        }
    }

    /**
     * Determines whether the player has accepted a reward, this is used in Enemies cardsLevelTwo
     *
     * @return true if the player has accepted the reward, false otherwise.
     */
    public boolean getAcceptedReward() {
        synchronized (lock) {
            return acceptedReward;
        }
    }

    /**
     * Updates the player's status regarding whether they have accepted a reward.
     *
     * @param acceptedReward the new status indicating if the player has accepted the reward;
     */
    public void setAcceptedReward(boolean acceptedReward) {
        synchronized (lock) {
            this.acceptedReward = acceptedReward;
        }
    }

    /**
     * Retrieves the player lock associated with this class
     *
     * @return the object used as a lock for synchronization
     */
    public MyLock getLock() {
        return lock;
    }

    /**
     * Returns the score board associated with the player. It is populated in the end phase of the game
     * @return the personal scoreboard of this player.
     */
    public ScoreBoard getScoreBoard() {
        return scoreBoard;
    }

    public void decreaseCrewMemberToRemove(){
        synchronized (lock) {
            crewMembersToBeRemoved--;
        }
    }

    /**
     * Removes the given good from the list of the most valuable goods to be removed.
     * See usage of {@link Player#setMostValuableGoods(ArrayList)}
     * @param good the good to be removed.
     */
    public void removeGoodToBeRemoved(Goods good){
        synchronized (lock){
            mostValuableGoods.remove(good);
        }
    }

    /**
     * Decreases the number of battery to be removed
     */
    public void decreaseBatteryToBeRemoved(){
        synchronized (lock){
            batteryToBeRemoved--;
        }
    }


}
