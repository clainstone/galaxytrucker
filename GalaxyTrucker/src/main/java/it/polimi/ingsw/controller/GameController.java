package it.polimi.ingsw.controller;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.turnHandler.ChoosingRocketTurnHandler;
import it.polimi.ingsw.controller.turnHandler.TurnHandlerContainer;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.exceptions.ExpiredTimerException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.concurrent.*;

/**
 * The {@code GameController} class is the central component in the server-side architecture
 * responsible for managing the flow and logic of a single game instance.
 * This class initializes game components, processes incoming player commands, sending them to the correct state machine,
 * and sends updates back to the clients.
 */
public class GameController implements Controller {
    private static final Logger logger = LogManager.getLogger(GameController.class);
    private final CyclicBarrier barrier = new CyclicBarrier(2);
    private final int BUILDING_TIMER_DURATION = 10000;
    private final int GAME_END_TIMER_DURATION = 30000;
    private final Server server;
    private final boolean DELAY_ENABLED = false;
    private final int LONG_DELAY_TIME = 2000;
    private final int SHORT_DELAY_TIME = 500;

    private final ExecutorService updateExecutor = Executors.newSingleThreadExecutor();

    /**
     * Represents the current game instance within the GameController.
     * Serves as the main model entity managing core gameplay functionalities,
     * including game state, players, and flight board operations.
     */
    private Game game;
    private ConcurrentHashMap<String, PlayerFiniteStateMachine> playersControllerMap;

    /**
     * Represents the callback to execute when the timer expires during the building phase.
     */
    private final Runnable buildingTimerCallback = () -> {
        ArrayList<Player> players = new ArrayList<>(game.getActivePlayerList());
        for (Player player : players) {
            PlayerFiniteStateMachine finiteStateMachine = this.getPlayerFiniteStateMachine(player);
            finiteStateMachine.timerCallBack();
        }
    };
    private TurnHandlerContainer turnHandlerContainer;
    private CardVisitor cardVisitor;
    private CustomTimer buildingTimer;
    private CustomTimer gameEndTimer;
    /**
     * Represents the callback to execute when the timer expires (waiting for a reconnection of a player when only one
     * player remains).
     */
    private final Runnable gameEndCallback = () -> {
        game.computeFinalScore();
        endGame();
    };
    private int numOfConnectedPlayers;
    private EventRegistry eventRegistry;


/*================================CONSTRUCTORS AREA==================================*/
    public GameController(Server server) {
        this.server = server;
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Starts the game by initializing various components such as the game instance, players' controllers,
     * the game timer, and turn handler. Coordinates the setup required for the game to begin.
     *
     * @param startMessage the initial input command that contains setup details for starting the game
     */
    public void start(InputCommand startMessage) {
        this.game = new Game(startMessage);
        cardVisitor = new CardVisitor(game, this);
        buildingTimer = new CustomTimer(this, BUILDING_TIMER_DURATION, buildingTimerCallback);
        gameEndTimer = new CustomTimer(this, GAME_END_TIMER_DURATION, gameEndCallback);
        playersControllerMap = new ConcurrentHashMap<>();
        eventRegistry = new EventRegistry();
        turnHandlerContainer = new TurnHandlerContainer(this);
        turnHandlerContainer.setTurnHandler(new ChoosingRocketTurnHandler(this, turnHandlerContainer));
        numOfConnectedPlayers = game.getActivePlayerList().size();
        createPlayersController();
    }

    public void increaseNumOfConnectedPlayers() {
        numOfConnectedPlayers++;
    }

    public void decreaseNumOfConnectedPlayers() {
        numOfConnectedPlayers--;
    }

    /**
     * Sends an output message to the {@link Server} class in order to be forwarded to all player playing this game
     *
     * @param message the {@link MessageBean} object to be sent.
     */
    public void sendMessage(MessageBean message) {
        try {
            updateExecutor.execute(() -> {
                logger.debug("Sending message: {}", message.getPrompt());
                logger.debug("Message sent to: {}", message.getPrivateInfoReceiver());
                logger.debug("The PlayerState sent is" + message.getPlayerStateName());
                logger.debug("Active players size " + game.getActivePlayerList().size() + "Defeated players size " + game.getDefeatedPlayersList().size());
                server.processGameMessages(message, this);
            });
        } catch (RejectedExecutionException e) {
            logger.debug(e.getMessage());
        }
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
     * Handles the current player's turn by delegating the execution to the {@link TurnHandlerContainer}.
     */
    public void handleTurn() {
        turnHandlerContainer.handleTurn();
    }

    /**
     * Ends the game by transitioning all defeated players into the end state
     * and sending a termination message to the game controller.
     * This method retrieves the list of defeated players from the game instance and
     * iterates through each player. For each player, the method transitions their
     * finite state machine to the "END" state. Following this, a {@code MessageBean}
     * object is created, marked with a poison flag to indicate termination.
     */
    public void endGame() {
        ArrayList<Player> players = new ArrayList<>(game.getDefeatedPlayersList());
        players.addAll(game.getActivePlayerList());

        //Update Player to be able to print final score infos
        for (Player player : players) {
            MessageBean messageBean = new MessageBean();
            messageBean.setPlayer(player);
            sendMessage(messageBean);
        }

        //Executes final transition for all players
        for (Player player : players) {
            getPlayerFiniteStateMachine(player).transition(PlayerStateName.END);
        }

        MessageBean messageBean = new MessageBean();
        //Kills this game
        messageBean.setPoison(true);

        try {
            buildingTimer.stop();
            gameEndTimer.stop();
        } catch (ExpiredTimerException e) {
            logger.debug("Timer already stopped");
        }
        sendMessage(messageBean);
        updateExecutor.shutdown();
    }

    /**
     * Adds an event to the event registry.
     *
     * @param event the event to be added to the registry.
     */
    public void addEvent(Event event) {
        eventRegistry.addEvent(event);
    }

/*================================GETTERS AREA==================================*/
    public int getNumOfConnectedPlayers() {
        return numOfConnectedPlayers;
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
     * Retrieves the instance of {@link TurnHandlerContainer} associated with the current {@code GameController}.
     * The {@code TurnHandlerContainer} is responsible for managing the logic of turn handling
     * and its synchronization to ensure thread-safe operations.
     */
    public TurnHandlerContainer getTurnHandlerContainer() {
        return turnHandlerContainer;
    }

    /**
     * Retrieves the {@link CustomTimer} instance associated with the {@code GameController} that is used during the
     * building phase of the game
     *
     * @return the {@link CustomTimer} instance used to manage the game timer.
     */
    public CustomTimer getBuildingTimer() {
        return buildingTimer;
    }

    /**
     * Retrieves the {@link CustomTimer} instance associated with the {@code GameController} that is used to keep track
     * of the time passed since that only one player has remained active in the game
     *
     * @return the timer associated with this task
     */
    public CustomTimer getGameEndTimer() {
        return gameEndTimer;
    }

    /**
     * Retrieves the current instance of the {@link CardVisitor} associated with this {@code GameController}.
     * The {@code CardVisitor} is responsible for implementing the visitor pattern for handling specific card logic.
     */
    public CardVisitor getCardVisitor() {
        return cardVisitor;
    }

    /**
     * Retrieves the {@link CyclicBarrier} instance used by the {@code GameController}.
     *
     * @return the {@link CyclicBarrier} instance utilized by the {@code GameController}.
     */
    public CyclicBarrier getBarrier() {
        return barrier;
    }

    /**
     * Gets the event registry.
     *
     * @return the event registry.
     */
    public EventRegistry getEventRegistry() {
        return eventRegistry;
    }

    /**
     * Gets if the delayed mode of the game is enabled.
     *
     * @return true if the delayed mode is enabled, false otherwise.
     */
    public boolean isDelayEnabled() {
        return DELAY_ENABLED;
    }

    /**
     * Gets the long delay time expressed in milliseconds.
     *
     * @return the long delay time.
     */
    public int getLongDelayTime() {
        return LONG_DELAY_TIME;
    }

    /**
     * Gets the short delay time expressed in milliseconds.
     *
     * @return the short delay time.
     */
    public int getShortDelayTime() {
        return SHORT_DELAY_TIME;
    }

//*================================SETTERS AREA==================================*/
    /**
     * SetGame for testing Controller
     */
    public void setGame(Game game) {
        this.game = game;
    }

    /**
     * SetEventRegistry for testing Controller
     */
    public void setEventRegistry(EventRegistry eventRegistry) {
        this.eventRegistry = eventRegistry;
    }

    /**
     *
     */
    public void setTurnHandlerContainer(TurnHandlerContainer turnHandlerContainer) {
        this.turnHandlerContainer = turnHandlerContainer;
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

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * Forward the input message coming from the network to the {@link PlayerFiniteStateMachine} associated with
     * the sender
     *
     * @param message the message to be forwarded. It includes the name of the command to be executed and (if presents)
     *                its attributes
     */
    @Override
    public void acceptMessage(InputCommand message) {
        logger.debug("Receiving comand" + message.getCommand());
        switch (message.getCommand()) {
            case DIS, RECONN -> {
                synchronized (this) {
                    Player player = game.getPlayerByNickname(message.getSender());
                    getPlayerFiniteStateMachine(player).acceptMessage(message);
                }
            }
            default -> {
                synchronized (this) {
                    if (numOfConnectedPlayers <= 1) {
                        MessageBean messageBean = new MessageBean(message.getSender());
                        messageBean.setPrompt("The game has been stopped due to insufficient players, wait for a reconnection");
                        messageBean.setStatusCode(it.polimi.ingsw.beans.StatusCode.BAD_REQUEST);
                        messageBean.setMessageId(message.getMessageId());
                        sendMessage(messageBean);
                        return;
                    }
                }
                Player player = game.getPlayerByNickname(message.getSender());
                getPlayerFiniteStateMachine(player).acceptMessage(message);
            }
        }
    }
}

