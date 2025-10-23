package it.polimi.ingsw.controller.playerController;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;

/**
 * The PlayerFiniteStateMachine class represents the finite state machine
 * associated with a player in the game. It manages the player's current state
 * and transitions between different states based on game events and player actions.
 * This class utilizes the State design pattern, where each {@link PlayerState}
 * implementation defines the behavior for a specific state, and the
 * PlayerFiniteStateMachine delegates actions to the current state.
 *
 * @see PlayerState
 * @see PlayerStateName
 */
@JsonIgnoreProperties(value = {"player", "game", "commonLock"})
public class PlayerFiniteStateMachine {
    private final String playerName;
    private final Game game;
    private final GameController gameController;
    private PlayerState currentState;
    private MessageBean cachedMessageBean;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Constructs a PlayerFiniteStateMachine instance for a Player in the context of a specific Game.
     *
     * @param player the player associated with this finite state machine
     * @param game   the game instance associated with this finite state machine
     */
    public PlayerFiniteStateMachine(Player player, Game game, GameController gameController) {
        this.game = game;
        this.gameController = gameController;
        this.playerName = player.getNickname();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Initializes the finite state machine by setting its initial state.
     * This method is called during the initialization chain of the controller
     * to prepare the FSM for processing player actions, starting with the {@code CHOOSING_ROCKET} state.
     */
    public synchronized void startExecution() {
        currentState = PlayerStateName.CHOOSING_ROCKET.createState(this, game);
    }

    /**
     * Sets the state passed as parameter as the current state
     */
    public synchronized void transition(PlayerStateName newState) {
        currentState = newState.createState(this, game);
    }

    /**
     * Forwards an {@link InputCommand} message to the current state of the player's FSM
     * for processing. The FSM (context) delegates the handling of the message to its {@code currentState} object.
     * The {@code currentState} object, which is an instance of a concrete {@link PlayerState}
     * implementation, will then define how to react to the given message. This allows
     * for varying behavior depending on the player's current situation in the game
     * The specific {@code PlayerState} implementation of {@code acceptMessage} will
     * validate the message and perform actions or state transitions accordingly.
     *
     * @param message the {@link InputCommand} message received from the player,
     *                representing an action or input.
     * @see PlayerState#acceptMessage(InputCommand)
     */
    public synchronized void acceptMessage(InputCommand message) {
        currentState.acceptMessage(message);
    }

    /**
     * Invokes the timer-based callback mechanism on the current state of the player's
     * finite state machine.
     * The implementation delegates the behavior to the current state, allowing state-specific
     * logic to determine the appropriate actions or transitions in response to the timer event.
     */
    public synchronized void timerCallBack() {
        currentState.timerCallBack();
    }

/*================================GETTERS AREA==================================*/
    /**
     * Retrieves the player associated with this finite state machine
     *
     * @return the Player instance linked to this finite state machine
     */
    public synchronized Player getPlayer() {
        return game.getPlayerByNickname(playerName);
    }

    /**
     * Gets the game where this FSM machine has been instantiated
     *
     * @return the reference to current game
     */
    public synchronized Game getGame() {
        return game;
    }

    /**
     * Retrieves the name of the player
     *
     * @return the name of the player
     */
    public synchronized String getPlayerName() {
        return playerName;
    }

    public GameController getGameController() {
        return gameController;
    }

    public MessageBean getCachedMessageBean() {
        return cachedMessageBean;
    }

    /**
     * Getter needed for Testing
     */
    public PlayerState getCurrentState() {
        return currentState;
    }

//*================================SETTERS AREA==================================*/
    public void setCachedMessageBean(MessageBean cachedMessageBean) {
        this.cachedMessageBean = cachedMessageBean;
    }

    /**
     * Setter needed for Testing
     */
    public void setCurrentState(PlayerState currentState) {
        this.currentState = currentState;
    }
}
