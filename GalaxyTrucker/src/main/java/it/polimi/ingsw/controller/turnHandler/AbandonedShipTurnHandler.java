package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;



public class AbandonedShipTurnHandler extends TurnHandler {
    private Player playerInTurn;

    private int crewMembersToBeRemoved;


    public AbandonedShipTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        if(playerInTurn.getDecidedToLand()){
            int lostDays = game.getAttributeExtractorVisitor().getLostDays();
            int gainedCredits = game.getAttributeExtractorVisitor().getGainedCredits();
            playerInTurn.addCredits(gainedCredits);
            game.getFlightBoard().addPlayerPos(playerInTurn.getNickname(), -lostDays);
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setPlayer(playerInTurn);
            messageBean.setFlightBoard(game.getFlightBoard());
            messageBean.setPrompt("You gained" + gainedCredits + " credits but you lost " + lostDays + " days");
            send(messageBean);

            MessageBean messageBean2 = new MessageBean();
            messageBean2.setPrompt("A player decided to land");
            sendToAll(messageBean2);

            coreFunction();
        }
        else{
            String nextPlayerNick = game.getFlightBoard().getNextPlayer(playerInTurn.getNickname());
            if(nextPlayerNick==null){
                MessageBean messageBean = new MessageBean();
                messageBean.setPrompt("No one decided to land");
                sendToAll(messageBean);
                coreFunction();
            }
            else{
                playerInTurn = game.getPlayerByNickname(nextPlayerNick);
                playerInTurn.setDecidedToLand(false);
                playerInTurn.setCrewMembersToBeRemoved(crewMembersToBeRemoved);
                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CHOOSING_TO_LAND);
            }


        }
    }

    @Override
    public void start() {

        //Gets the nickname of the first player in flight order
        String firstPlayer = game.getFlightBoard().getFirstPlayer();
        playerInTurn = game.getPlayerByNickname(firstPlayer);

        //Retrieves from the attribute extractor the number of cre
        crewMembersToBeRemoved = game.getAttributeExtractorVisitor().getLostCrewMembers();


        playerInTurn.setDecidedToLand(false);
        playerInTurn.setCrewMembersToBeRemoved(crewMembersToBeRemoved);
        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CHOOSING_TO_LAND);

    }
}
