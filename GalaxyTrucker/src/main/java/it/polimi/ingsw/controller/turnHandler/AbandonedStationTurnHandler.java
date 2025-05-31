package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;


/**
 * Handle turns of the Abandoned Station card.
 */
public class AbandonedStationTurnHandler extends TurnHandler {
    private Player playerInTurn;
    private ArrayList<Goods> goodsList;
    private int requiredCrewMembers;

    public AbandonedStationTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        if (playerInTurn.getDecidedToLand()) {

            //The player decides to land so needs to receive bonuses/penalties
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());

            //If the player decided to land, he loses days.
            int lostDays = game.getAttributeExtractorVisitor().getLostDays();

            registerEvent(LogUtils.get(EventType.LOSING_FLIGHT_DAYS, lostDays), messageBean, playerInTurn.getNickname());

            //Moves the player back in the flight route
            game.getFlightBoard().addPlayerPos(playerInTurn.getNickname(), -lostDays);

            messageBean.setPlayer(playerInTurn);
            messageBean.setFlightBoard(game.getFlightBoard());
            registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Abandoned Station"), messageBean);
            send(messageBean);
            coreFunction();
        } else {

            //The player decided not to land, so the turn needs to be passed to the next player
            String nextPlayerNick = game.getFlightBoard().getNextPlayer(playerInTurn.getNickname());
            if (nextPlayerNick == null) {

                //If the current player was the last player in flight order.
                MessageBean messageBean = new MessageBean();
                registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Abandoned Station"), messageBean);
                send(messageBean);

                coreFunction();
            } else {

                //If the current player was not the last player in flight order.
                MessageBean messageBean = new MessageBean();

                playerInTurn = game.getPlayerByNickname(nextPlayerNick);
                playerInTurn.setDecidedToLand(false);

                //A player is receiving the turn
                registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "choose to land on the Abandoned Station"), messageBean, playerInTurn.getNickname());
                send(messageBean);

                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CHOOSING_TO_LAND);
            }
        }
    }

    @Override
    public void start() {

        MessageBean messageBean = new MessageBean();


        //Gets the nickname of the first player in flight order
        String firstPlayer = game.getFlightBoard().getFirstPlayer();
        playerInTurn = game.getPlayerByNickname(firstPlayer);

        //Reset the attribute that indicates if decide to land
        playerInTurn.setDecidedToLand(false);

        //A player is receiving the turn
        registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "choose to land on the Abandoned Station"), messageBean, playerInTurn.getNickname());
        send(messageBean);

        //Moves the player to the state where he can choose to land and wait until the choice have been made
        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CHOOSING_TO_LAND);

    }

}
