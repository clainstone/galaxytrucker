package it.polimi.ingsw.controller.playerController;

import it.polimi.ingsw.messages.InputCommand;

/**
 * This interface is used to implements the command design pattern
 */
@java.lang.FunctionalInterface
public interface Command {
    void execute(InputCommand message);
}




