package it.polimi.ingsw.controller;

import it.polimi.ingsw.finitestatemachine.FirstLevelState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Game.GameState;

import java.util.Map;

public class GameController implements Controller {
    /**
     * List to all players finite state machines to keep track of their behavior inside the game
     */
    Map<String, FirstLevelState> fsmMachineList;
    /**
     * Represents the current state of this game
     */
    GameState gameState;
    /**
     * Reference to an ItemGenerator
     */
    //ItemGenerator itemGenerator; meglio fare un metodo apposta
    Game game;
    public GameController(){

    }

    public Map<String, FirstLevelState> getFsmMachineList() {
        return fsmMachineList;
    }

    public GameState getGameState() {
        return gameState;
    }

    public Game getGame() {
        return game;
    }


}
