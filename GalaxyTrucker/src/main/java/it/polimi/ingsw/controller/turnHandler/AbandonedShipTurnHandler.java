package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;

public class AbandonedShipTurnHandler extends TurnHandler {
    private Player playerInTurn;


    public AbandonedShipTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        if(playerInTurn.decidedToLand()){
            int lostDays = game.getAttributeExtractorVisitor().getLostDays();
            int gainedCredits = game.getAttributeExtractorVisitor().getCredits();
            playerInTurn.addCredits(gainedCredits);
            game.getFlightRoute().addPlayerPos(playerInTurn.getNickname(), -lostDays);
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setPlayer(playerInTurn);
            messageBean.setFlightBoard(game.getFlightBoard());
            messageBean.setPrompt("You gained" + gainedCredits + " credits but you lost " + lostDays + " days");
            send(messageBean);

            MessageBean messageBean2 = new MessageBean();
            messageBean2.setPrompt("A player decided to land");
            messageBean2.setPromptForAll(true);
            send(messageBean2);

            coreFunction();
        }
        else{
            String nextPlayerNick = game.getFlightRoute().getNextPlayer(playerInTurn.getPlayerState());
            if(nextPlayerNick==null){
                MessageBean messageBean = new MessageBean();
                messageBean.setPrompt("No one decided to land");
                sendToAll(messageBean);
                coreFunction();
            }
            else{
                playerInTurn = game.getPlayerByNickname(nextPlayerNick);
                playerInTurn.setDecidedToLand(false);
                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CHOOSING_TO_LAND);
            }


        }
    }

    @Override
    public void start() {
        int lostCrewMembers = game.getAttributeExtractorVisitor().getLostCrewMembers();
        String firstPlayer = game.getFlightRoute().getFirstPlayer();
        playerInTurn = game.getPlayerByNickname(firstPlayer);



        playerInTurn.setDecidedToLand(false);
        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CHOOSING_TO_LAND);

    }
}
