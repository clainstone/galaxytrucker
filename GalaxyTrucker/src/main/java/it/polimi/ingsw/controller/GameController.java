package it.polimi.ingsw.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.turnHandler.ChoosingRocketTurnHandler;
import it.polimi.ingsw.controller.turnHandler.TurnHandlerContainer;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.network.Server;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CyclicBarrier;

/**
 * The {@code GameController} class is the central component in the server-side architecture
 * responsible for managing the flow and logic of a single game instance.
 * This class initializes game components, processes incoming player commands, sending them to the correct state machine,
 * and sends updates back to the clients.
 */
public class GameController implements Controller {
    private static final Logger logger = LogManager.getLogger(GameController.class);
    private final CyclicBarrier barrier = new CyclicBarrier(2);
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
    private final Server server;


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
     * in the current game. This is a part of the initialization chain of the game
     */
    private void createPlayersController() {
        for (Player player : game.getActivePlayerList()) {
            PlayerFiniteStateMachine playerFiniteStateMachine = new PlayerFiniteStateMachine(player, game, this);
            playersControllerMap.put(player.getNickname(), playerFiniteStateMachine);
        }
        for (PlayerFiniteStateMachine playerFiniteStateMachine : playersControllerMap.values()) {
            sendAllGameModel(playerFiniteStateMachine.getPlayerName());
            playerFiniteStateMachine.startExecution();
        }
    }

    /**
     * Sends the entire game model to the player in the game for the first time
     *
     * @param player the player to whom the game model is to be sent
     */
    private void sendAllGameModel(String player) {
        MessageBean messageBean = new MessageBean(player);
        messageBean.setGame(game);
        sendMessage(messageBean);
    }


    /**
     * Forward the input message coming from the network to the {@link PlayerFiniteStateMachine} associated with
     * the sender
     * @param message the message to be forwarded. It includes the name of the command to be executed and (if presents)
     *                its attributes
     */
    public void acceptMessage(InputCommand message) {
        Player player = game.getPlayerByNickname(message.getSender());
        getPlayerFiniteStateMachine(player).acceptMessage(message);
    }

    /**
     * Sends an output message to the {@link Server} class in order to be forwarded to all player playing this game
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
     *
     * @return the {@link CyclicBarrier} instance utilized by the {@code GameController}.
     */
    public CyclicBarrier getBarrier() {
        return barrier;
    }

}

