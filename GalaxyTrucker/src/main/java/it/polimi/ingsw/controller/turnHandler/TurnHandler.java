package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;

import java.util.ArrayList;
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
    protected int registeredPlayers;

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
     * Executes the core logic for the game turn, managing player registrations,
     * turn transitions, and endgame conditions.
     * This method increments the count of registered players and triggers game logic
     * once the number of registered players equals the starting players. The coreFunction
     * handles the following tasks:
     * - Checks and processes defeat conditions for all active players.
     * - Determines whether the game should end based on the active players or an empty deck.
     * - Computes final scores and transitions to the game-ending phase if the end condition is met.
     */
    protected void coreFunction(){
        registeredPlayers++;
        if(registeredPlayers==startingPlayers){
            ArrayList<Player> playersList = new ArrayList<>(game.getActivePlayerList());
            for(Player player : playersList){
                if(checkLoss(player)) defeat(player);
            }
            if(game.getActivePlayerList().isEmpty() || game.getFlightBoard().getGameDeck().isEmpty()){
                computeFinalScore();
                endGame();
            }
            else{
                sendGameUpdate();
                String firstPlayerNick = game.getFirstPlayerName();
                Player player = game.getPlayerByNickname(firstPlayerNick);
                gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.TURN_CARD);
            }
        }
    }


    /**
     * Starts the execution of the turn sequence.
     */
    public abstract void start();

    /**
     * Retrieves the next player in the flight order, relative to the provided player.
     *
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
     *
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
     * Shuts down the executor associated with this {@code TurnHandler}.
     * This method signals the {@link ExecutorService} to transition into a shutdown state
     */
    public void shutDownExecutor() {
        executor.shutdown();
    }

    /**
     * Checks whether the specified player has lost the game.
     * This method determines the loss condition for a player by
     * evaluating if the player is explicitly marked as lost
     * or if the game-specific loss condition applies to the player.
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
     * @param player the player to be marked as defeated
     */
    protected void defeat(Player player) {
        game.defeatPlayer(player);
        MessageBean messageBean = new MessageBean(player.getNickname());
        messageBean.setGame(game);
        messageBean.setPrompt("You have lost");
        send(messageBean);
        gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.LOST);
    }

    /**
     * Computes and finalizes the final scores for all players in the game.
     */
    protected void computeFinalScore(){
        game.computeFinalScore();
    }

    /**
     * Ends the game by transitioning all defeated players into the end state
     * and sending a termination message to the game controller.
     * This method retrieves the list of defeated players from the game instance and
     * iterates through each player. For each player, the method transitions their
     * finite state machine to the "END" state. Following this, a {@code MessageBean}
     * object is created, marked with a poison flag to indicate termination.
     */
    protected void endGame() {
        ArrayList<Player> players = new ArrayList(game.getDefeatedPlayersList());
        for (Player player : players) {
            gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.END);
        }
        MessageBean messageBean = new MessageBean();

        //Kills this game
        messageBean.setPoison(true);
        send(messageBean);
    }

    /**
     * Sends an update about the game's current state to the game controller.
     * This method creates a {@code MessageBean} instance, populates it with
     * the current game state, and delegates the message sending to the {@code send} method.
     */
    protected void sendGameUpdate(){
        MessageBean messageBean = new MessageBean();
        messageBean.setGame(game);
        send(messageBean);
    }


}
