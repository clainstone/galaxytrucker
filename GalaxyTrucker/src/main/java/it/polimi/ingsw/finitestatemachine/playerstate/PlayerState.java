package it.polimi.ingsw.finitestatemachine.playerstate;

import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.model.Game.Game;

/**
 * Interface representing the state of a player in a finite state machine (FSM) during the game.
 * The PlayerState defines the behavior and transitions for a player's state.
 */

public interface PlayerState {


    /**
     * Handles the actions required when entering a new player state with a specific message in the finite state machine.
     */
    public void enter();

    /**
     * Processes the provided message to perform cleanup or finalization tasks specific to the state being exited.
     */
    public void exit();

    /**
     * Processes the provided message and performs the corresponding actions in the player's current state
     * in the finite state machine.
     * @param message the message containing details or commands to be handled by the player's current state
     */
    public void acceptMessage(InputMessage message);

    public String getName();


}
