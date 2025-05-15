package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;

public class StardustTurnHandler extends TurnHandler {
    Player playerInTurn;

    public StardustTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        String nextPlayer = game.getFlightRoute().getPreviousPlayer(playerInTurn.getNickname());
        if(nextPlayer != null) {
            playerInTurn = game.getPlayerByNickname(nextPlayer);
            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CALCULATING_EXPOSED_CONNECTORS);
        }
        else{
            MessageBean messageBean = new MessageBean();
            messageBean.setPrompt("All players have calculated exposed connectors");
            sendToAll(messageBean);

            coreFunction();
        }
    }

    @Override
    public void start() {
        String lastPlayer = game.getFlightRoute().getLastPlayer();
        playerInTurn = game.getPlayerByNickname(lastPlayer);

        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CALCULATING_EXPOSED_CONNECTORS);
    }
}
