package it.polimi.ingsw.controller;


import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Game.Game;

import java.util.concurrent.LinkedBlockingQueue;

/**
 * Represents the abstraction or a controller used in MVC pattern
 */

public interface Controller {
    /**
     * Represents an instance of the Game class, serving as the core entity of the application.
     */
    Game game = new Game();


    /**
     * Gives access to the LinkedBlockingQueue of InputMessages addressed towards the Model present in this Controller.
     * @return the LinkedBlockingQueue of InputMessages going towards the Model
     */
    LinkedBlockingQueue<InputMessage> getInboundQueue();





    //crea il controller, crea il game con tutto il model comprese le fsm -> inizializza il daemon -> fa partire il daemon

}
