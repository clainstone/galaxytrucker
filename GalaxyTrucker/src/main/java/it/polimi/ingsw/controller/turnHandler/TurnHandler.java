package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Abstract class that provides the base implementation for handling turns in the game.
 * This class is designed to manage the sequence of operations for each turn in a game
 * and delegate specific behavior to its subclasses.
 */
public abstract class TurnHandler {
    protected GameController gameController;
    protected Game game;
    private ExecutorService executor;
    protected TurnHandlerContainer turnHandlerContainer;
    protected Integer startingPlayers;

    public TurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        this.gameController = gameController;
        this.game = gameController.getGame();
        executor = Executors.newSingleThreadExecutor();
        this.startingPlayers = game.getActivePlayerList().size();
        this.turnHandlerContainer = turnHandlerContainer;
    }

    /**
     * Handles the execution of the current turn's operations in a separate thread.
     * This method utilizes an {@link ExecutorService} to manage concurrency, ensuring that
     * turn-specific logic defined within the runnable task is executed asynchronously.
     */
    public void handleTurn() {
        executor.execute(runnable);
    }

    /**
     * A Runnable instance designed to define the execution of turn-specific logic
     * within the {@link TurnHandler}.
     */
    Runnable runnable = new Runnable() {
        @Override
        public void run() {
            handle();
        }
    };

    /**
     * Defines the abstract method to handle the core logic of a game turn.
     * This method is intended to be implemented by subclasses of {@code TurnHandler},
     * providing specific behavior for managing the operations and flow of a game turn.
     */
    protected abstract void handle();

    /**
     * Starts the execution of the turn sequence.
     */
    public abstract void start();

    /**
     * Retrieves the next player in the flight order, relative to the provided player.
     * @param player the current player for which to find the next player in the flight order
     * @return the next player in the flight order
     * @throws IndexOutOfBoundsException if the player is the last player in flight order
     */
    protected Player getNextPlayerInFlightOrder(Player player) throws IndexOutOfBoundsException {
        FlightRoute flightRoute = game.getFlightRoute();
        return flightRoute.getNextPlayer(player);
    }

    /**
     * Retrieves the previous player in the flight order, relative to the provided player.
     * @param player the current player for whom to find the previous player in the flight order
     * @return the previous player in the flight order
     * @throws IndexOutOfBoundsException if the player is the first player in the flight order
     */
    protected Player getPreviousPlayerInFlightOrder(Player player) throws IndexOutOfBoundsException {
        FlightRoute flightRoute = game.getFlightRoute();
        return flightRoute.getPreviousPlayer(player);
    }

    /**
     * Handles the timer action for all active players in the game.
     * This method asynchronously triggers the timerCallBack() function of the
     * PlayerFiniteStateMachine associated with each active player. The execution
     * is delegated to a separate thread through an executor service
     */
    public void handleTimerAction() {
        executor.execute(() -> {
            for (Player player : game.getActivePlayerList()) {
                PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                finiteStateMachine.timerCallBack();
            }
        });
    } /////////problemi nel caso il timer arrivi quando sta cambiando lo stato


    /**
     * Sends a message to the game controller for further processing.
     */
    protected void send(MessageBean messageBean){
        gameController.sendMessage(messageBean);
    }

    /**
     * Sends the given message to all relevant recipients by setting the
     * prompt-for-all flag on the provided message and delegating the
     * send operation to the game controller.
     * @param messageBean the message to be sent
     */
    protected void sendToAll(MessageBean messageBean){
        messageBean.setPromptForAll(true);
        send(messageBean);
    }

    /**
     * Shuts down the executor associated with this {@code TurnHandler}.
     * This method signals the {@link ExecutorService} to transition into a shutdown state
     */
    public void shutDownExecutor() {
        executor.shutdown();
    }

}
