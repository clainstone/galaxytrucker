package it.polimi.ingsw.controller;


import it.polimi.ingsw.model.Game.Game;

/**
 * Represents the abstraction or a controller used in MVC pattern
 */

public interface Controller {
    /**
     * Represents an instance of the Game class, serving as the core entity of the application.
     */
    Game game = new Game();





    //crea il controller, crea il game con tutto il model comprese le fsm -> inizializza il daemon -> fa partire il daemon

}
