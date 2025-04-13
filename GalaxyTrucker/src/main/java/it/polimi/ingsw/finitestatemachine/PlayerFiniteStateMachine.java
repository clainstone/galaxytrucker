package it.polimi.ingsw.finitestatemachine;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.finitestatemachine.playerstate.start.StartPlayerState;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.beans.ModelStateBean;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.player.Player;
import it.polimi.ingsw.finitestatemachine.playerstate.*;

/**
 * The PlayerFiniteStateMachine class represents the finite state machine (FSM) associated with a
 * player in the game. The FSM manages the transitions and behavior of a player's states during gameplay.
 */

@JsonIgnoreProperties(value = {"player", "game", "commonLock"})
public class PlayerFiniteStateMachine {
    private Player player;
    private PlayerState currentState;
    private String playerName;
    private Game game;
    private Object commonLock;
    /**
     * Constructs a PlayerFiniteStateMachine instance for a Player in the context of a specific Game.
     *
     * @param player the player associated with this finite state machine
     * @param game   the game instance associated with this finite state machine
     */
    public PlayerFiniteStateMachine(Player player, Game game, Object commonLock) {
        this.player = player;
        this.game = game;
        currentState = new StartPlayerState(game, this);
        this.playerName = player.getNickname();
        this.commonLock = commonLock;
    }

    /**
     *
     * @param player
     * @param game
     * @deprecated
     */
    public PlayerFiniteStateMachine(Player player, Game game) {
        this.player = player;
        this.game = game;
        currentState = new StartPlayerState(game, this);
        this.playerName = player.getNickname();

    }

    /**
     * Retrieves the player associated with this finite state machine
     *
     * @return the Player instance linked to this finite state machine
     */

    public Player getPlayer() {
        return player;
    }


    /**
     * Sets the state passed as parameter as the current state
     */
    public void transition(PlayerState newState) {
        currentState = newState;
    }

    /**
     * Reads the command arrived from the player and apply the logic based on message attributes
     *
     * @param message the message arrived from the player
     */
    public void acceptMessage(InputMessage message) {
        currentState.acceptMessage(message);
    }

    /**
     * Gets the current state of the player in the game
     *
     * @return the reference to playerState
     */
    public PlayerState getCurrentState() {
        return currentState;
    }


    public void setCurrentState(PlayerState currentState) {
        this.currentState = currentState;
    }

    /**
     * Gets the game where this FSM machine has been instantiated
     *
     * @return the reference to current game
     */
    public Game getGame() {
        return game;
    }

    /**
     * Retrieves the name of the player
     * @return the name of the player
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Retrieves the lock used by players to manage game turns. It is used as a semaphore to stop other playerState threads
     * when the super user is doing system routines.
     * @return
     */
    public Object getCommonLock() {
        return commonLock;
    }

    /**
     * Sets the common lock
     */
    public void setCommonLock(Object commonLock) {
        this.commonLock = commonLock;
    }

}
