package it.polimi.ingsw.controller;

import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.ModelStateMessage;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Game.GameState;

import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;

public class GameController implements Controller {
    /*
     * Represents the current game instance within the GameController.
     * Serves as the main model entity managing core game functionalities,
     * including game state, players, and flight board operations.
     */
    private Game game;
    private GameState gameState;
    private LinkedBlockingQueue<InputMessage> inboundQueue = new LinkedBlockingQueue<>();
    public GameController(InputMessage startMessage, LinkedBlockingQueue<InputMessage> inboundQueue
    ,LinkedBlockingQueue<ModelStateMessage> outboundQueue) {


    }






}
