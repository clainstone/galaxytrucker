package it.polimi.ingsw.controller.gamestate;

import it.polimi.ingsw.controller.*;

abstract public class GameState {
    GameController gameController;

    public GameController getGameController() {
        return gameController;
    }
}
