package it.polimi.ingsw.controller;


import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;

import java.util.concurrent.LinkedBlockingQueue;

/**
 * Represents the abstraction or a controller used in MVC pattern
 */

public interface Controller {
    public abstract void acceptMessage(InputCommand message);
}
