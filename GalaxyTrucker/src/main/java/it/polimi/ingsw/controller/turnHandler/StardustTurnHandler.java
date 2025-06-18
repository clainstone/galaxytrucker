package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

/**
 * Handle turn of Stardust card.
 */
public class StardustTurnHandler extends TurnHandler {
    Player playerInTurn;

    public StardustTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        //Updates local references
        if(playerInTurn!=null) playerInTurn = updatePlayer(playerInTurn);
        String nextPlayer =getPreviousPlayer(playerInTurn.getNickname());
        if(nextPlayer != null) {
            playerInTurn = game.getPlayerByNickname(nextPlayer);

            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "calculate exposed connectors" ), messageBean, playerInTurn.getNickname() );
            send(messageBean);

            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CALCULATING_EXPOSED_CONNECTORS);
        }
        else{
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Stardust"), messageBean);
            send(messageBean);

            coreFunction();
        }
    }

    @Override
    public void start() {
        String lastPlayer = getLastPlayer();
        playerInTurn = game.getPlayerByNickname(lastPlayer);

        MessageBean messageBean = new MessageBean();
        registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "calculate exposed connectors" ), messageBean, playerInTurn.getNickname() );
        send(messageBean);

        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CALCULATING_EXPOSED_CONNECTORS);
    }
}
