package it.polimi.ingsw.controller.gamestate;

import it.polimi.ingsw.controller.*;

/**
 * This class represents a generic game state. Every concrete class contains methods to perform action globally on
 * the model, so not only to a single player attributes.
 */
abstract public class GameState {
    GameController gameController;

    public GameController getGameController() {
        return gameController;
    }
}
