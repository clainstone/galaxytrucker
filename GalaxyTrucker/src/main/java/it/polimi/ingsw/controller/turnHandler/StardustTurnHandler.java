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

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor.
     *
     * @param gameController       the current {@link GameController} associated with the player in turn.
     * @param turnHandlerContainer {@link TurnHandlerContainer} used for the correct synchronization with switching between turns.
     */
    public StardustTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * calculates the number of exposed connectors for player in turn and the next player.
     * it's used to calculate the number of lost day flight.
     *
     * @see PlayerStateName#CALCULATING_EXPOSED_CONNECTORS
     */
    @Override
    protected void handle() {
        //Updates local references
        if (playerInTurn != null) playerInTurn = updatePlayer(playerInTurn);
        String nextPlayer = getPreviousPlayer(playerInTurn.getNickname());
        if (nextPlayer != null) {
            playerInTurn = game.getPlayerByNickname(nextPlayer);

            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "calculate exposed connectors"), messageBean, playerInTurn.getNickname());
            send(messageBean);

            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CALCULATING_EXPOSED_CONNECTORS);
        } else {
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Stardust"), messageBean);
            send(messageBean);

            coreFunction();
        }
    }

    /**
     * this method sets the PlayerInTurn and makes a transition to the Calculating_Exposes_Connectors state.
     * {@link it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine#transition(PlayerStateName)}
     */
    @Override
    public void start() {
        String lastPlayer = getLastPlayer();
        playerInTurn = game.getPlayerByNickname(lastPlayer);

        MessageBean messageBean = new MessageBean();
        registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "calculate exposed connectors"), messageBean, playerInTurn.getNickname());
        send(messageBean);

        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CALCULATING_EXPOSED_CONNECTORS);
    }
}
