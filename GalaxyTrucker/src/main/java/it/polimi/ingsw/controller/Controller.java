package it.polimi.ingsw.controller;


import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;

import java.io.IOException;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Represents the abstraction or a controller used in MVC pattern
 */

public interface Controller {
    public abstract void acceptMessage(InputCommand message) throws IOException;
}
