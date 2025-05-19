package it.polimi.ingsw.controller;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.turnHandler.ChoosingRocketTurnHandler;
import it.polimi.ingsw.controller.turnHandler.TurnHandlerContainer;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.network.Server;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.*;

public class GameController implements Controller {
    /*
     * Represents the current game instance within the GameController.
     * Serves as the main model entity managing core game functionalities,
     * including game state, players, and flight board operations.
     */
    private Game game;
    private ConcurrentHashMap<String, PlayerFiniteStateMachine> playersControllerMap;
    private TurnHandlerContainer turnHandlerContainer;
    private CardVisitor cardVisitor;
    private CustomTimer timer;
    private Server server;

    private final CyclicBarrier barrier = new CyclicBarrier(2);

    private static Logger logger = LogManager.getLogger(GameController.class);


    public GameController(Server server) {
        this.server = server;
    }

    /**
     * Starts the game by initializing various components such as the game instance, players' controllers,
     * the game timer, and turn handler. Coordinates the setup required for the game to begin.
     *
     * @param startMessage the initial input command that contains setup details for starting the game
     */
    public void start(InputCommand startMessage) {
        this.game = new Game(startMessage);
        cardVisitor = new CardVisitor(game, this);
        timer = new CustomTimer(this, 30000);
        playersControllerMap = new ConcurrentHashMap<>();
        turnHandlerContainer = new TurnHandlerContainer(this);
        turnHandlerContainer.setTurnHandler(new ChoosingRocketTurnHandler(this, turnHandlerContainer));
        createPlayersController();
    }

    /**
     * Initializes and populates the `playersControllerMap` with PlayerFiniteStateMachine instances for all active players
     * in the current game.
     */
    private void createPlayersController() {
        for (Player player : game.getActivePlayerList()) {
            PlayerFiniteStateMachine playerFiniteStateMachine = new PlayerFiniteStateMachine(player, game, this);
            playersControllerMap.put(player.getNickname(), playerFiniteStateMachine);
        }
        for(PlayerFiniteStateMachine playerFiniteStateMachine : playersControllerMap.values()) {
            sendAllGameModel(playerFiniteStateMachine.getPlayerName());
            playerFiniteStateMachine.startExecution();
        }
    }

    /**
     * Sends the game model to the player in the game for the first time
     * @param player the player to whom the game model is to be sent
     */
    private void sendAllGameModel(String player){
        MessageBean messageBean = new MessageBean(player);
        messageBean.setGame(game);
        sendMessage(messageBean);
    }



    /**
     * Sends the message to the player who is the sender of this message
     *
     * @param message the messaged sent
     */
    public void acceptMessage(InputCommand message) {
        Player player = game.getPlayerByNickname(message.getSender());
        getPlayerFiniteStateMachine(player).acceptMessage(message);
    }

    /**
     * Sends a message to the outbound message queue.
     *
     * @param message the {@link MessageBean} object to be sent.
     */
    public void sendMessage(MessageBean message) {
        server.processGameMessages(message, this);
        logger.debug("Sending message: {}", message.getPrompt());
        logger.debug("Message sent to: {}", message.getPromptReceiver());
        logger.debug("The PlayerState sent is" + message.getPlayerStateName());
    }

    /**
     * Retrieves the current game instance managed by the GameController.
     *
     * @return the current instance of the Game object.
     */
    public Game getGame() {
        return game;
    }

    /**
     * Retrieves the {@link PlayerFiniteStateMachine} instance associated with the specified player.
     *
     * @param player the {@link Player} instance for which the finite state machine is to be retrieved
     * @return the {@link PlayerFiniteStateMachine} associated with the given player, or null if no finite state machine exists for the player
     */
    public PlayerFiniteStateMachine getPlayerFiniteStateMachine(Player player) {
        PlayerFiniteStateMachine playerFiniteStateMachine = playersControllerMap.get(player.getNickname());
        if (playerFiniteStateMachine == null) logger.error("PlayerFiniteStateMachine should not be null");
        return playerFiniteStateMachine;
    }

    /**
     * Retrieves the instance of {@link TurnHandlerContainer} associated with the current {@code GameController}.
     * The {@code TurnHandlerContainer} is responsible for managing the logic of turn handling
     * and its synchronization to ensure thread-safe operations.
     */
    public TurnHandlerContainer getTurnHandlerContainer() {
        return turnHandlerContainer;
    }

    /**
     * Retrieves the {@link CustomTimer} instance associated with the {@code GameController}.
     *
     * @return the {@link CustomTimer} instance used to manage the game timer.
     */
    public CustomTimer getTimer() {
        return timer;
    }

    /**
     * Retrieves the current instance of the {@link CardVisitor} associated with this {@code GameController}.
     * The {@code CardVisitor} is responsible for implementing the visitor pattern for handling specific card logic.
     */
    public CardVisitor getCardVisitor() {
        return cardVisitor;
    }

    /**
     * Handles the current player's turn by delegating the execution to the {@link TurnHandlerContainer}.
     */
    public void handleTurn() {
        turnHandlerContainer.handleTurn();
    }

    /**
     * Retrieves the {@link CyclicBarrier} instance used by the {@code GameController}.
     * @return the {@link CyclicBarrier} instance utilized by the {@code GameController}.
     */
    public CyclicBarrier getBarrier() {
        return barrier;
    }

}

