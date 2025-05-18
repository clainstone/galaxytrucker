package it.polimi.ingsw.controller.playerController;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.controller.playerController.playerstate.start.ChoosingRocketState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;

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
    private GameController gameController;
    /**
     * Constructs a PlayerFiniteStateMachine instance for a Player in the context of a specific Game.
     *
     * @param player the player associated with this finite state machine
     * @param game   the game instance associated with this finite state machine
     */
    public PlayerFiniteStateMachine(Player player, Game game, GameController gameController) {
        this.player = player;
        this.game = game;
        this.gameController = gameController;
        this.playerName = player.getNickname();
    }

    public synchronized void startExecution() {
        currentState = PlayerStateName.CHOOSING_ROCKET.createState(this, game);
    }


    /**
     * Retrieves the player associated with this finite state machine
     *
     * @return the Player instance linked to this finite state machine
     */
    public synchronized Player getPlayer() {
        return player;
    }


    /**
     * Sets the state passed as parameter as the current state
     */
    public synchronized void transition(PlayerStateName newState) {
        currentState = newState.createState(this, game);
    }

    /**
     * Reads the command arrived from the player and apply the logic based on message attributes
     *
     * @param message the message arrived from the player
     */
    public synchronized void acceptMessage(InputCommand message) {
        currentState.acceptMessage(message);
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
     * @return the name of the player
     */
    public synchronized String getPlayerName() {
        return playerName;
    }

    public GameController getGameController() {
        return gameController;
    }

    /**
     * Invokes the timer-based callback mechanism on the current state of the player's
     * finite state machine.
     * The implementation delegates the behavior to the current state, allowing state-specific
     * logic to determine the appropriate actions or transitions in response to the timer event.
     */
    public synchronized void timerCallBack(){
        currentState.timerCallBack();
    }

}
