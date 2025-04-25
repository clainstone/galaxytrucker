package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.controller.CustomTimer;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.controller.visitor.TimerVisitor;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;

public abstract class TurnHandler {
    protected GameController gameController;
    protected Game game;
    public TurnHandler(GameController gameController) {
        this.gameController = gameController;
        this.game = gameController.getGame();
    }

    public abstract void handleTurn();

    public void handleTimerAction() {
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

    public GameController getGameController() {
        return gameController;
    }

}
