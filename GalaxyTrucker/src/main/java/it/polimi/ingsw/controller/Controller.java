package it.polimi.ingsw.controller;


import it.polimi.ingsw.messages.InputCommand;

import java.io.IOException;

/**
 * Represents the abstraction or a controller used in MVC pattern
 */

public interface Controller {
/*================================PUBBLIC METHODS AREA==================================*/
    public abstract void acceptMessage(InputCommand message) throws IOException;
}
