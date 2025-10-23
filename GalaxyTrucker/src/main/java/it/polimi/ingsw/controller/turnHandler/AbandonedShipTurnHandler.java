package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

/**
 * Handle turns of the Abandoned Ship card.
 */
public class AbandonedShipTurnHandler extends TurnHandler {
    private Player playerInTurn;

    private int crewMembersToBeRemoved;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor.
     *
     * @param gameController       the current {@link GameController} associated with the player in turn.
     * @param turnHandlerContainer {@link TurnHandlerContainer} used for the correct synchronization with switching between turns.
     */
    public AbandonedShipTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * This method processes the current player's decision about whether to board the Abandoned Ship
     * and manages the subsequent game flow.
     * if the players decides to land he gains credits but gets a penalty of gays lost, but if the player
     * decides not to land the turn is passed to the next player.
     */
    @Override
    protected void handle() {
        //Updates local references
        if (playerInTurn != null) playerInTurn = updatePlayer(playerInTurn);
        if (playerInTurn.getDecidedToLand()) {

            //The player decides to land so needs to receive bonuses/penalties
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

            registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Abandoned Ship"), messageBean);
            send(messageBean);

            coreFunction();

        } else {

            //The player decided not to land, so the turn needs to be passed to the next player
            String nextPlayerNick = getNextPlayer(playerInTurn.getNickname());
            if (nextPlayerNick == null) {

                //If the current player was the last player in flight order.
                MessageBean messageBean = new MessageBean();
                registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Abandoned Ship"), messageBean);
                send(messageBean);

                coreFunction();
            } else {

                //If the current player was not the last player in flight order.
                MessageBean messageBean = new MessageBean();

                playerInTurn = game.getPlayerByNickname(nextPlayerNick);
                playerInTurn.setDecidedToLand(false);
                playerInTurn.setCrewMembersToBeRemoved(crewMembersToBeRemoved);

                //A player is receiving the turn
                registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "choose to land on the Abandoned Ship"), messageBean, playerInTurn.getNickname());
                send(messageBean);

                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CHOOSING_TO_LAND);
            }


        }
    }


    /**
     * Starts the handling for the abandoned ship turn.
     * This method initializes the turn by determining the first player in flight order
     */
    @Override
    public void start() {
        MessageBean messageBean = new MessageBean();
        crewMembersToBeRemoved = game.getAttributeExtractorVisitor().getLostCrewMembers();

        //Gets the nickname of the first player in flight order
        String firstPlayer = getFirstPlayer();
        playerInTurn = game.getPlayerByNickname(firstPlayer);

        //Reset the attribute that indicates if decide to land
        playerInTurn.setDecidedToLand(false);
        playerInTurn.setCrewMembersToBeRemoved(crewMembersToBeRemoved);
        //A player is receiving the turn
        registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "choose to land on the Abandoned Ship"), messageBean, playerInTurn.getNickname());
        send(messageBean);

        //Moves the player to the state where he can choose to land and wait until the choice have been made
        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.CHOOSING_TO_LAND);

    }
}
