package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.model.Game.Game;

/**
 * The TurnHandlerContainer class acts as a wrapper for managing an instance of {@link TurnHandler}.
 * It provides synchronized access to handle turns and timer actions while facilitating the dynamic
 * replacement of the current {@code TurnHandler}.
 * This class ensures thread-safe operations related to turn handling and timer actions by synchronizing
 * the methods that interact with the underlying {@code TurnHandler}.
 */
public class TurnHandlerContainer {
    private TurnHandler turnHandler;
    private GameController gameController;


    public TurnHandlerContainer(GameController gameController) {
        this.gameController = gameController;
        this.turnHandler = new ChoosingRocketTurnHandler(gameController, this);
    }

    /**
     * Updates the current {@code TurnHandler} with a new instance.
     * This method shuts down the executor of the current {@code TurnHandler},
     * replaces it with the provided one, and then initializes and starts the new {@code TurnHandler}.
     * @param turnHandler the new {@code TurnHandler} instance to set and start
     */
    public synchronized void setTurnHandler(TurnHandler turnHandler) {
        this.turnHandler.shutDownExecutor();
        this.turnHandler = turnHandler;
        this.turnHandler.start();
    }

    /**
     * Handles the execution of the current turn's logic in a thread-safe manner.
     */
    public synchronized void handleTurn() {
        turnHandler.handleTurn();
    }

    /**
     * Executes the timer action for all active players in the game in a synchronized manner.
     */
    public synchronized void handleTimerAction() {
        turnHandler.handleTimerAction();
    }
}
