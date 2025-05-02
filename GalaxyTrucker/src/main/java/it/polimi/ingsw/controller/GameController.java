package it.polimi.ingsw.controller;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.turnHandler.ChoosingRocketTurnHandler;
import it.polimi.ingsw.controller.turnHandler.TurnHandler;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Game.GameState;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.controller.visitor.CardVisitor;

import java.util.HashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Phaser;
import java.util.concurrent.TimeUnit;

public class GameController implements Controller {
    /*
     * Represents the current game instance within the GameController.
     * Serves as the main model entity managing core game functionalities,
     * including game state, players, and flight board operations.
     */
    private Game game;
    private GameState gameState;
    private final LinkedBlockingQueue<InputCommand> inboundQueue;
    private final LinkedBlockingQueue<MessageBean> outboundQueue;
    private HashMap<String, PlayerFiniteStateMachine> playersControllerMap;
    private Phaser phaser;
    private volatile TurnHandler turnHandler;
    private CardVisitor cardVisitor;
    private CustomTimer timer;

    public GameController(LinkedBlockingQueue<InputCommand> inboundQueue
            , LinkedBlockingQueue<MessageBean> outboundQueue) {
        this.inboundQueue = inboundQueue;
        this.outboundQueue = outboundQueue;
    }

    /**
     * Starts the game by initializing various components such as the game instance, players' controllers,
     * the game timer, and turn handler. Coordinates the setup required for the game to begin.
     * @param startMessage the initial input command that contains setup details for starting the game
     */
    public void start(InputCommand startMessage) {
        cardVisitor = new CardVisitor(game, this);
        timer = new CustomTimer(this, 30000);
        this.game = new Game(startMessage, outboundQueue);
        playersControllerMap = new HashMap<>();
        this.phaser = new Phaser(game.getActivePlayerList().size());
        turnHandler = new ChoosingRocketTurnHandler(this);
        createPlayersController();
    }

    /**
     * Used to listen messages coming from network module
     */
    public void listen() {
        while (true) {
            try {
                InputCommand message = inboundQueue.take();
                if (message.getCommand().equals("POISON")) break;
                //pericoloso, possibili spam creano una quantitá enorme di thread
                new Thread(() -> acceptMessage(message)).start();
                Thread.sleep(1);
            } catch (InterruptedException e) {
                System.out.println("ERROR : InterruptedException has been thrown in GameController listener"); //non deve andare al player é di debug
                e.printStackTrace();
            }

        }
    }

    private void createPlayersController() {
        for (Player player : game.getActivePlayerList()) {
            playersControllerMap.put(player.getNickname(), new PlayerFiniteStateMachine(player, game, phaser, this));
        }
    }

    /**
     * Sends the message to the player who is the sender of this message
     *
     * @param message the messaged sent
     */
    public void acceptMessage(InputCommand message) {
        Player player = game.getPlayerByNickname(message.getSender());
        player.getLock().lock();
        getPlayerFiniteStateMachine(player).acceptMessage(message);
        player.getLock().unlock();
    }

    /**
     * Send the message to the network module
     *
     * @param message the message to be sent
     */
    public void sendMessage(MessageBean message) {
        synchronized (outboundQueue) {
            try {
                System.out.println("Tutto ha funzionato"); //debug
                outboundQueue.offer(message, 1, TimeUnit.DAYS);
            } catch (InterruptedException e) {
                System.out.println("ERRORE : sendMessage interruptedexception");
            }
        }
    }

    public Game getGame() {
        return game;
    }

    public PlayerFiniteStateMachine getPlayerFiniteStateMachine(Player player) {
        return playersControllerMap.get(player.getNickname());
    }

    public TurnHandler getTurnHandler() {
        return turnHandler;
    }

    public CustomTimer getTimer() {
        return timer;
    }

    public void setTurnHandler(TurnHandler turnHandler) {
        this.turnHandler = turnHandler;
        this.turnHandler.start();
    }

    public CardVisitor getCardVisitor() {
        return cardVisitor;
    }

    public void setCardVisitor(CardVisitor cardVisitor) {
        this.cardVisitor = cardVisitor;
    }
}

