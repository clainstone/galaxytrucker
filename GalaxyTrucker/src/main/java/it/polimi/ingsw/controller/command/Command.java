package it.polimi.ingsw.controller.command;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.messages.Message;

/**
 * @author alessandro
 * @date 3/25/25
 */
public interface Command {

    public void execute(Message message, GameController gameController);
}
