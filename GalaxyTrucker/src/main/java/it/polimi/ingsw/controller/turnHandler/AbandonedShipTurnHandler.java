package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;


public class AbandonedShipTurnHandler extends TurnHandler {
    private Player playerInTurn;

    private int crewMembersToBeRemoved;


    public AbandonedShipTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        if(playerInTurn.getDecidedToLand()){
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());


            //If the player decided to land, he gains the credits and the days lost
            int lostDays = game.getAttributeExtractorVisitor().getLostDays();
            int gainedCredits = game.getAttributeExtractorVisitor().getGainedCredits();

            registerEvent(LogUtils.get(EventType.LOSING_FLIGHT_DAYS, lostDays), messageBean, playerInTurn.getNickname());
            registerEvent(LogUtils.get(EventType.RECEIVING_CREDITS, gainedCredits), messageBean, playerInTurn.getNickname());

            //Adds the credits and remove days to the player
            playerInTurn.addCredits(gainedCredits);
            game.getFlightBoard().addPlayerPos(playerInTurn.getNickname(), -lostDays);

            messageBean.setPlayer(playerInTurn);
            messageBean.setFlightBoard(game.getFlightBoard());
            send(messageBean);

        }
        else{
            String nextPlayerNick = game.getFlightBoard().getNextPlayer(playerInTurn.getNickname());
            if(nextPlayerNick==null){
                MessageBean messageBean = new MessageBean();
                registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Abandoned Ship"), messageBean);
                send(messageBean);

                coreFunction();
            }
            else{
                MessageBean messageBean = new MessageBean();

                playerInTurn = game.getPlayerByNickname(nextPlayerNick);
                playerInTurn.setDecidedToLand(false);
                playerInTurn.setCrewMembersToBeRemoved(crewMembersToBeRemoved);

                //A player is receiving the turn
                registerEvent(LogUtils.get(EventType.RECEIVING_TURN, playerInTurn.getNickname() ), messageBean, playerInTurn.getNickname() );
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
        registerEvent(LogUtils.get(EventType.RECEIVING_TURN, playerInTurn.getNickname() ), messageBean, playerInTurn.getNickname() );

        //Moves the player to the state where he can choose to land and wait until the choice have been made
        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CHOOSING_TO_LAND);

    }
}
