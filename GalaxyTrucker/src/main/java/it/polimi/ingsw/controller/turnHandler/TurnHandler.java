package it.polimi.ingsw.controller.turnHandler;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.CustomTimer;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.controller.visitor.TimerVisitor;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.MessageWrapper;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;

import java.util.ArrayList;

public abstract class TurnHandler {
    protected GameController gameController;
    protected Game game;

    public TurnHandler(GameController gameController) {
        this.gameController = gameController;
        this.game = gameController.getGame();
    }

    public abstract void handleTurn();

    public abstract void start();

    public synchronized void handleTimerAction() {
        for (Player player : game.getPlayerList()) {
            player.getLock().lock();
            try {
                PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                PlayerState currentState = finiteStateMachine.getCurrentState();
                currentState.acceptTimerVisitor(new TimerVisitor());
            } finally {
                player.getLock().unlock();
            }
        }
    }

    public synchronized GameController getGameController() {
        return gameController;
    }

    /**
     * Sends and update private attributes of this message only to the player who owns this state
     * An example of private attributes are : prompt to be displayed on screen, playerHand, ship, current firepower,
     * current credits and so on
     *
     * @param message the message to be sent, it contains only deltas about previous state
     */
    public synchronized void send(MessageBean message) {
        try {
            message.serialize();
            MessageWrapper messageWrapper = new MessageWrapper(message.getSerializedString(), message.getMessageId());
            gameController.sendMessage(messageWrapper);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    /**
     * Sends and update private attributes of this message to all players. An example of private attributes are : prompt to
     * be displayed on screen, playerHand, ship, current firepower, current credits and so on
     *
     * @param message the message to be sent, it contains only deltas about previous state
     */
    public synchronized void sendToAll(MessageBean message) {
        ArrayList<String> promptReceiversList = message.getPromptReceivers();
        promptReceiversList.addAll(gameController.getGame().getPlayerNickList()); //getPlayerNickList restituisce la lista di tutti i giocatori in gioco
        send(message);
    }

    public Player getNextPlayerInFlightOrder(Player player) throws IndexOutOfBoundsException {
        FlightRoute flightRoute = game.getFlightRoute();
        return flightRoute.getNextPlayer(player);
    }

    public Player getPreviousPlayerInFlightOrder(Player player) throws IndexOutOfBoundsException {
        FlightRoute flightRoute = game.getFlightRoute();
        return flightRoute.getPreviousPlayer(player);
    }

}
