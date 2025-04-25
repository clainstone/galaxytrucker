package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandState;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandStateTrial;
import it.polimi.ingsw.model.Player.Player;

public class ChoosingRocketTurnHandler extends TurnHandler {

    public ChoosingRocketTurnHandler(GameController gameController) {
        super(gameController);
    }

    @Override
    public void handleTurn() {
        for (Player player : getGameController().getGame().getPlayerList()) {
            player.getLock().lock();
            PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
            if (gameController.getGame().isTrial()) {
                finiteStateMachine.transition(new EmptyHandStateTrial(game, finiteStateMachine));
            } else finiteStateMachine.transition(new EmptyHandState(game, finiteStateMachine));
            player.getLock().unlock();
        }
    }
}
