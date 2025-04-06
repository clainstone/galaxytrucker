package it.polimi.ingsw.controller;


import it.polimi.ingsw.model.Game.Game;

/**
 * Represents the abstraction or a controller used in MVC pattern
 */

public interface Controller {
    /**
     * Reference to the only one game the controller administrates
     */
    Game game = new Game();

}
