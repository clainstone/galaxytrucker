package it.polimi.ingsw.model.player;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Ship.*;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Player class
 *
 * @author Alessandro Palliccia
 */
@JsonIgnoreProperties(value = { "game" , "isSuperUser" })
public class Player {
    private String nickname;
    private boolean playerIsOnline;
    private RocketColor rocketColor;
    private int credits;
    private boolean firstPlayer;
    private int playerPos;
    private boolean droppedOut;
    private Ship ship;
    private PlayerHand hand;
    private PlayerFiniteStateMachine finiteStateMachine;
    private Game game;
    private boolean isSpectator;
    private boolean isSuperUser;
    private Lock lock;
    /**
     * Indicate if the player has been doubled during the activation of a card. If this flag is true right after
     * the end of the activation of a card, the player is eliminated
     */
    private boolean potentiallyDead;

    /**
     * Class constructor
     *
     * @param nickname the name of the player
     * @param game     reference to current game
     */
    public Player(String nickname, Game game, CyclicBarrier cyclicBarrier) { //nickname is checked in the controller
        this.nickname = nickname;
        lock = new ReentrantLock();
        playerIsOnline = true;
        potentiallyDead = false;
        credits = 0;
        firstPlayer = false;
        playerPos = 0;
        droppedOut = false;
        this.game = game;
        isSpectator = false;
        ship = new Ship(this);
        hand = new PlayerHand(this);
        finiteStateMachine = new PlayerFiniteStateMachine(this, game, cyclicBarrier);
    }

    /**
     * Class constructor
     *
     * @param nickname the name of the player
     * @param game     reference to current game
     * @deprecated
     */
    public Player(String nickname, Game game) { //nickname is checked in the controller
        this.nickname = nickname;
        playerIsOnline = true;
        potentiallyDead = false;
        credits = 0;
        firstPlayer = false;
        playerPos = 0;
        droppedOut = false;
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
     * Gets the reference to the PlayerFiniteStateMachine associated with the player
     *
     * @return the instance of the PlayerFiniteStateMachine
     */

    public PlayerFiniteStateMachine getFiniteStateMachine() {
        return finiteStateMachine;
    }


    public void setFiniteStateMachine(PlayerFiniteStateMachine finiteStateMachine) {
        this.finiteStateMachine = finiteStateMachine;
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
     * @return if a player is online
     */
    public boolean isOnline() {
        if (playerIsOnline) return true;
        else return false;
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
        playerPos = pos;
        return;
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
     * @return if the player is not connected to the game right now
     */
    public boolean isDroppedOut() {
        if (droppedOut) return true;
        else return false;
    }

    /**
     * @return the hand of the player
     */
    public PlayerHand getPlayerHand() {
        return hand;
    }

    /**
     * Getter of doubled attribute
     *
     * @return if the player has been doubled
     */
    public boolean getIfDoubled() {
        return potentiallyDead;
    }

    /**
     * Setter of doubled attribute
     *
     * @param flag is true if the player has been doubled
     */
    public void setIfDoubled(boolean flag) {
        potentiallyDead = flag;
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


    /**
     * Triggers player's finite state machine input
     * @param message the input message to be used as input
     */
    public void acceptMessage(InputMessage message) {
        finiteStateMachine.acceptMessage(message);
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



}
