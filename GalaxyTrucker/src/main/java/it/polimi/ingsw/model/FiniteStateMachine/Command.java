package it.polimi.ingsw.model.FiniteStateMachine;

import it.polimi.ingsw.messages.InputMessage;

/**
 * This interface is used to implements the command design pattern
 */
@java.lang.FunctionalInterface
public interface Command {
    void execute(InputMessage message);
}




