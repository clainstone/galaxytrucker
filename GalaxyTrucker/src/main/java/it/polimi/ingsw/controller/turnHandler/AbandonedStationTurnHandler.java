package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Player.Player;
import org.apache.logging.log4j.message.Message;

import java.util.ArrayList;

public class AbandonedStationTurnHandler extends TurnHandler {
    private Player playerInTurn;
    private ArrayList<Goods> goodsList;
    private int requiredCrewMembers;

    public AbandonedStationTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        if(playerInTurn.decidedToLand()) {
            int lostDays = game.getAttributeExtractorVisitor().getLostDays();
            game.getFlightRoute().addPlayerPos(playerInTurn.getNickname(), -lostDays);
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setPlayer(playerInTurn);
            messageBean.setFlightBoard(game.getFlightBoard());
            messageBean.setPrompt("You lost " + lostDays + " days");
            send(messageBean);

            MessageBean messageBean2 = new MessageBean();
            messageBean2.setPrompt("A player decided to land");
            messageBean2.setPromptForAll(true);
            send(messageBean2);

            coreFunction();
        }
        else{
            String nextPlayer = game.getFlightRoute().getNextPlayer(playerInTurn.getNickname());
            if(nextPlayer!=null) playerInTurn = game.getPlayerByNickname(nextPlayer);
            findPlayerWhoCanLand(nextPlayer);
        }
    }

    @Override
    public void start() {
        requiredCrewMembers = game.getAttributeExtractorVisitor().getRequiredCrewMembers();
        String firstPlayer = game.getFlightRoute().getFirstPlayer();
        playerInTurn = game.getPlayerByNickname(firstPlayer);

        goodsList = game.getAttributeExtractorVisitor().getGoodsList();

        String nextPlayer = firstPlayer;
        findPlayerWhoCanLand(nextPlayer);
    }

    private void findPlayerWhoCanLand(String nextPlayer){
        while(nextPlayer!=null){
            if(playerInTurn.getShip().getCrewMembers() >= requiredCrewMembers){
                playerInTurn.setTemporaryGoods(goodsList);
                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CHOOSING_TO_LAND);
                return;
            }
            else{
                MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                messageBean.setPrompt("You can't land on this planet");
                send(messageBean);
            }
            nextPlayer = game.getFlightRoute().getNextPlayer(playerInTurn.getNickname());
            if(nextPlayer!=null) playerInTurn = game.getPlayerByNickname(nextPlayer);
        }
        MessageBean messageBean = new MessageBean();
        messageBean.setPrompt("No one can land on this planet due to crew members scarcity");
        sendToAll(messageBean);
        coreFunction();
    }
}
