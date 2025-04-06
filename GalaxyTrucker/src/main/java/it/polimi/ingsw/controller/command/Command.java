package it.polimi.ingsw.controller.command;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.messages.Message;

/**
 * @author Alessandro Palliccia
 * Every concrete class that implements this interface represents the most basic command that a player can execute
 *  * during his game.
 * Every subclass overrides execute method with the needed implementation to perform that action.
 */
public interface Command {
    /**
     * This method executes the command of the current implementation of Command interface.
     * @param message this is the message where this method takes parameters to perform actions on the model
     * @param gameController a reference to the gameController
     */
    public void execute(Message message, GameController gameController);
}
