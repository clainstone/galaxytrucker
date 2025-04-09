package it.polimi.ingsw.finitestatemachine.playerstate;

import it.polimi.ingsw.messages.Message;

/**
 * Interface representing the state of a player in a finite state machine (FSM) during the game.
 * The PlayerState defines the behavior and transitions for a player's state.
 */

public interface PlayerState {
    String name = new String();
    /**
     * Executes actions required when entering a new state in the finite state machine.
     * This method handles the initialization or setup tasks specific to the state being entered.
     */
    public void enter();

    /**
     * Handles the actions required when entering a new player state with a specific message in the finite state machine.
     * @param message the message containing details to handle during entry into the state
     */
    public void enter(Message message);

    /**
     * Performs some ending operation before changing state
     */
    public void exit();

    /**
     * Processes the provided message to perform cleanup or finalization tasks specific to the state being exited.
     * @param message the message containing details to handle during exit from the state
     */
    public void exit(Message message);

    /**
     * Processes the provided message and performs the corresponding actions in the player's current state
     * in the finite state machine.
     * @param message the message containing details or commands to be handled by the player's current state
     */
    public void acceptMessage(Message message);

    public String getName();


}
