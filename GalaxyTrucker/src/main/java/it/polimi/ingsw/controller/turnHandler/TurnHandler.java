package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Abstract class that provides the base implementation for handling turns in the game.
 * This class is designed to manage the sequence of operations for each turn in a game
 * and delegate specific behavior to its subclasses.
 */
public abstract class TurnHandler {
    private static final Logger logger = LogManager.getLogger(TurnHandler.class);
    private static final int X_OFFSET = 4;
    private static final int Y_OFFSET = 5;
    private final ExecutorService executor;
    protected GameController gameController;
    protected Game game;
    protected TurnHandlerContainer turnHandlerContainer;
    protected int startingPlayers;
    protected int registeredPlayers;
    protected String currentPlayerName;
    protected List<String> playerOrderList;
    /**
     * A Runnable instance designed to define the execution of turn-specific logic
     * within the {@link TurnHandler}.
     */
    Runnable runnable1 = new Runnable() {
/*================================OVERRIDDEN METHODS AREA==================================*/
        @Override
        public void run() {
            synchronized (gameController.getGame()) {
                handle();
            }
        }
    };
    /**
     * A predefined {@link Runnable} instance that encapsulates the logic for initiating
     * the execution of a turn-handling process. This runnable is designed to invoke
     * the {@code start()} method
     */
    Runnable runnable2 = new Runnable() {
/*================================OVERRIDDEN METHODS AREA==================================*/
        @Override
        public void run() {
            synchronized (gameController.getGame()) {
                start();
            }
        }

    };

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor
     *
     * @param gameController       the {@link GameController} associated with the player
     * @param turnHandlerContainer the {@link TurnHandlerContainer} that handles the player's turn
     */
    public TurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        this.gameController = gameController;
        this.game = gameController.getGame();
        executor = Executors.newSingleThreadExecutor();
        this.startingPlayers = game.getActivePlayerList().size();
        this.turnHandlerContainer = turnHandlerContainer;
        registeredPlayers = 0;
        playerOrderList = game.getFlightBoard().getPlayersOrderNicknameList();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Handles the execution of the current turn's operations in a separate thread.
     * This method uses an {@link ExecutorService} to manage concurrency, ensuring that
     * turn-specific logic defined within the runnable task is executed asynchronously.
     * This is commonly called in every subclass of {@code PlayerState} in
     * order to handle the action of passing a turn
     */
    public void handleTurn() {
        executor.execute(runnable1);
    }

    /**
     * Starts the execution of a specific runnable task in a separate thread.
     * This method leverages the {@link ExecutorService} provided in the class
     * to run the {@code runnable2} task asynchronously.
     * This is commonly called during the transition from a subclass of {@link TurnHandler} to another
     */
    public void startExecution() {
        executor.execute(runnable2);
    }

    /**
     * Starts the execution of the turn sequence.
     */
    public abstract void start();

    /**
     * Shuts down the executor associated with this {@code TurnHandler}.
     * This method signals the {@link ExecutorService} to transition into a shutdown state
     */
    public void shutDownExecutor() {
        executor.shutdown();
    }

/*================================GETTERS AREA==================================*/
    /**
     * Retrieves the nickname of the first player in the player's turn order list.
     *
     * @return the nickname of the first player in the turn order
     */
    protected String getFirstPlayer() {
        return playerOrderList.getFirst();
    }

    /**
     * Retrieves the nickname of the last player in the player's turn order list.
     *
     * @return the nickname of the last player in the turn order
     */
    protected String getLastPlayer() {
        return playerOrderList.getLast();
    }

/*================================NOT PUBBLIC METHODS AREA==================================*/
    /**
     * Defines the abstract method to handle the core logic of a game turn.
     * This method is intended to be implemented by subclasses of {@code TurnHandler},
     * providing specific behavior for managing the operations and flow of a game turn when a player passed it
     * This method is invoked by the {@code handleTurn()} method, which invokes the runnable task that invokes this method.
     */
    protected abstract void handle();

    /**
     * This method performs the following operations:
     * - Iterates through the list of active players and checks if each player meets the loss condition.
     * If a player has lost, they are marked as defeated.
     * - Determines if the game should end due to all players being eliminated or the game deck being empty.
     * If so, the final score is computed, and the game is ended.
     * - If the game has not ended, updates the game state by sending a game update message.
     * - Retrieves the first player's nickname and transitions his state to that where it needs to draw a card
     */
    protected void coreFunction() {

        ArrayList<Player> playersList = new ArrayList<>(game.getActivePlayerList());
        for (Player player : playersList) {
            if (checkLoss(player)) defeat(player);
        }
        playerOrderList = game.getFlightBoard().getPlayersOrderNicknameList();
        if (game.getActivePlayerList().isEmpty() || game.getFlightBoard().getGameDeck().isEmpty()) {
            computeFinalScore();
            endGame();
        } else {
            sendGameUpdate();
            String firstPlayerNick = getFirstPlayer();
            Player player = game.getPlayerByNickname(firstPlayerNick);
            gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.TURN_CARD);
        }
    }

    /**
     * Retrieves the next player in the flight order, relative to the provided player.
     *
     * @param player the current player for which to find the next player in the flight order
     * @return the next player in the flight order, null if the player is the first one
     */
    protected Player getNextPlayerInFlightOrder(Player player) {
        String nick = getNextPlayer(player.getNickname());
        return game.getPlayerByNickname(nick);
    }

    /**
     * Retrieves the previous player in the flight order, relative to the provided player.
     *
     * @param player the current player for whom to find the previous player in the flight order
     * @return the previous player in the flight order, null if the player is the first one
     */
    protected Player getPreviousPlayerInFlightOrder(Player player) {

        String nick = getPreviousPlayer(player.getNickname());
        return game.getPlayerByNickname(nick);
    }

    /**
     * Sends a message to the game controller for further processing.
     */
    protected void send(MessageBean messageBean) {
        gameController.sendMessage(messageBean);
    }

    /**
     * Sends the given message to all relevant recipients by setting the
     * prompt-for-all flag on the provided message and delegating the
     * send operation to the game controller.
     *
     * @param messageBean the message to be sent
     */
    protected void sendToAll(MessageBean messageBean) {
        messageBean.setPromptForAll(true);
        send(messageBean);
    }

    /**
     * Checks whether the specified player has lost the game.
     * This method determines the loss condition for a player by
     * evaluating if the player is explicitly marked as lost
     * or if the game-specific loss condition applies to the player.
     *
     * @param player the player whose loss condition is to be checked
     * @return {@code true} if the player has lost; {@code false} otherwise
     */
    protected boolean checkLoss(Player player) {
        return player.hasLost() || game.lossCheck(player);
    }

    /**
     * Marks the specified player as defeated in the game. This method triggers
     * the defeat logic by updating the game state and transitioning the player's
     * finite state machine to the "LOST" state.
     *
     * @param player the player to be marked as defeated
     */
    protected void defeat(Player player) {
        game.defeatPlayer(player);
        MessageBean messageBean = new MessageBean(player.getNickname());
        messageBean.setGame(game);
        messageBean.setPrompt("You have lost");
        send(messageBean);
        gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.DEFEATED);
    }

    /**
     * Computes and finalizes the final scores for all players in the game.
     */
    protected void computeFinalScore() {
        game.computeFinalScore();
    }

    protected void endGame() {
        gameController.endGame();

    }

    /**
     * Sends an update about the game's current state to the game controller.
     * This method creates a {@code MessageBean} instance, populates it with
     * the current game state, and delegates the message sending to the {@code send} method.
     */
    protected void sendGameUpdate() {
        MessageBean messageBean = new MessageBean();
        messageBean.setGame(game);
        send(messageBean);
    }

    /**
     * Converts the given argument(4-based) to 0-based
     */
    protected int xConverter(int x) {
        return x - X_OFFSET;
    }

    /**
     * Converts the given x-coordinate from the server's internal representation
     * back to the player's input representation.
     *
     * @param x the x-coordinate (server representation) to be transformed
     * @return the x-coordinate in the player's input representation (4-based)
     */
    protected int xConverterReverse(int x) {
        return x + X_OFFSET;
    }

    /**
     * Converts the given arguments(5-based) to 0-based
     */
    protected int yConverter(int y) {
        return y - Y_OFFSET;
    }

    /**
     * Converts the given y-coordinate from the server's internal representation
     * back to the player's input representation.
     *
     * @param y the y-coordinate (server representation) to be transformed
     * @return the y-coordinate in the player's input representation
     */
    protected int yConverterReverse(int y) {
        return y + Y_OFFSET;
    }

    /**
     * Executes the dice roll operation for a given player. This method triggers
     * the player's state transition to the "ROLL_DICE" state and waits for
     * the game controller's countdown latch to resume execution.
     *
     * @param player the current player initiating the dice roll
     */
    protected void rollDice(Player player) {
        MessageBean messageBean = new MessageBean();
        registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "roll the dice"), messageBean, player.getNickname());
        send(messageBean);
        gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.ROLL_DICE);
    }

    /**
     * Handles the transition of a player's state to the "ACCEPTING_REWARD" state
     *
     * @param player the player who is transitioning to the "ACCEPTING_REWARD" state
     */
    protected void decideRewardAcceptance(Player player) {
        MessageBean messageBean = new MessageBean();
        registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "decide whether to accept the reward"), messageBean, player.getNickname());
        send(messageBean);
        gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.ACCEPTING_REWARD);
    }

    /**
     * Removes destroyed components from the player's ship
     * and sends notifications regarding the impacted components. It also handles
     * the removal of single unattached components.
     *
     * @param direction      the direction of the shot causing the destruction
     * @param shotCoordinate the coordinate where the shot occurred
     * @param hitCoordinate  the coordinates of the impacted component on the player's ship
     * @param type           the type of the shot or event causing the destruction
     * @param player         the player whose ship is being updated
     * @param messageBean    the message bean
     * @throws InvalidIndexException      if the provided coordinates are invalid
     * @throws EmptyCoordinatesException  if the coordinates are empty or null
     * @throws SolderedComponentException if an error occurs with handling a soldered component
     */
    protected void removeDestroyedComponents(Direction direction, int shotCoordinate, Coordinates hitCoordinate, String type, Player player, MessageBean messageBean) throws InvalidIndexException, EmptyCoordinatesException, SolderedComponentException {
        ShipComponent shipComponent = player.getShip().getComponentAt(hitCoordinate);
        shipComponent.setIsSoldered(false);

        //Removes the component at the impact coordinates
        player.getShip().removeComponentAt(hitCoordinate);
        player.getShip().getShipDiscart().addComponent(shipComponent);
        registerEvent(LogUtils.get(EventType.DESTROYED_COMPONENT, xConverterReverse(hitCoordinate.getX()), yConverterReverse(hitCoordinate.getY()), type, direction), messageBean, player.getNickname());

        //Removes every tile not connected to any other
        ArrayList<ShipComponent> tilesRemoved = player.getShip().removeSingleComponents();
        for (ShipComponent tile : tilesRemoved) {
            Coordinates newCoordinates = tile.getCoordinates();
            registerEvent(LogUtils.get(EventType.DESTROYED_COMPONENT, xConverterReverse(newCoordinates.getX()), yConverterReverse(newCoordinates.getY()), type, direction), messageBean, player.getNickname());
            player.getShip().getShipDiscart().addComponent(tile);
        }
        messageBean.setPlayer(player);


    }

    /**
     * Registers a "system event" with the given text and updates the message bean.
     * The event is created with no associated player and added to the event registry.
     *
     * @param text        The text description of the event
     * @param messageBean The message bean to be updated with the new event
     */
    protected void registerEvent(String text, MessageBean messageBean) {
        Event event = new Event(null, text);
        messageBean.addEvent(event);
        gameController.addEvent(event);
    }

    /**
     * Registers a player-specific event with the given text and updates the message bean.
     * The event is created with the specified player and added to the event registry.
     *
     * @param text        The text description of the event
     * @param player      The nickname of the player associated with this event
     * @param messageBean The message bean to be updated with the new event
     */
    protected void registerEvent(String text, MessageBean messageBean, String player) {
        Event event = new Event(player, text);
        messageBean.addEvent(event);
        gameController.addEvent(event);
    }

    /**
     * Retrieves the next player's nickname in the game sequence, based on the provided player's nickname.
     * If the provided nickname corresponds to the last player in the sequence, this method returns null.
     *
     * @param nick the nickname of the current player
     * @return the nickname of the next player in the sequence, or null if the current player is the last
     */
    protected String getNextPlayer(String nick) {
        int index = playerOrderList.indexOf(nick);
        if (index == playerOrderList.size() - 1) return null;
        else return playerOrderList.get(index + 1);
    }

    /**
     * Retrieves the previous player's nickname in the game sequence, based on the provided player's nickname.
     * If the provided nickname corresponds to the first player in the sequence, this method returns null.
     *
     * @param nick the nickname of the current player
     * @return the nickname of the previous player in the sequence, or null if the current player is the first
     */
    protected String getPreviousPlayer(String nick) {
        int index = playerOrderList.indexOf(nick);
        if (index == 0) return null;
        else return playerOrderList.get(index - 1);
    }

    protected Player updatePlayer(Player player) {
        return game.getPlayerByNickname(player.getNickname());
    }
}
