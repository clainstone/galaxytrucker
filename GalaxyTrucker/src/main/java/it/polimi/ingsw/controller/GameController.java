package it.polimi.ingsw.controller;

import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Game.GameState;

import java.util.concurrent.LinkedBlockingQueue;

public class GameController implements Controller {
    /*
     * Represents the current game instance within the GameController.
     * Serves as the main model entity managing core game functionalities,
     * including game state, players, and flight board operations.
     */
    private Game game;
    private GameState gameState;
    private final LinkedBlockingQueue<InputMessage> inboundQueue;
    private final LinkedBlockingQueue<Message> outboundQueue;

    public GameController(InputMessage startMessage, LinkedBlockingQueue<InputMessage> inboundQueue
            , LinkedBlockingQueue<Message> outboundQueue) {
        this.inboundQueue = inboundQueue;
        this.outboundQueue = outboundQueue;
        this.game = new Game(startMessage, outboundQueue);
    }

    /**
     * Used to listen messages coming from network module
     */
    public void listen() {
        while (true) {
            try {
                InputMessage message = inboundQueue.take();
                if (message.getCommand().equals("POISON")) break;
                new Thread(() -> game.acceptMessage(message)).start();
                Thread.sleep(1);
            } catch (InterruptedException e) {
                System.out.println("ERROR : InterruptedException has been thrown in GameController listener"); //non deve andare al player é di debug
                e.printStackTrace();
            }

        }
    }

    //in teoria eredita il javadoc dall'interfaccia
    @Override
    public LinkedBlockingQueue<InputMessage> getInboundQueue() {
        return inboundQueue;
    }

}
