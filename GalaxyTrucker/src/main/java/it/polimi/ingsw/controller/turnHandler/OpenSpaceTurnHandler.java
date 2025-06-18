package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

/**
 * Handle turn of open space card
 */
public class OpenSpaceTurnHandler extends TurnHandler {
    Player playerInTurn;


    public OpenSpaceTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        //Updates local references
        if(playerInTurn!=null) playerInTurn = updatePlayer(playerInTurn);
        stepForward();

        String nextPlayer = getNextPlayer(playerInTurn.getNickname());

        //If exists a nex player in flight order, the turn is passed to him.
        if(nextPlayer != null) {
            playerInTurn = game.getPlayerByNickname(nextPlayer);
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "activate engines" ), messageBean, playerInTurn.getNickname() );
            send(messageBean);

            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_ENGINES);
        }
        //If no more player in flight order.
        else{
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Open Space"), messageBean);
            send(messageBean);
            coreFunction();
        }
    }


    @Override
    public void start() {

        String firstPlayer = getFirstPlayer();
        playerInTurn = game.getPlayerByNickname(firstPlayer);

        MessageBean messageBean = new MessageBean();
        registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "activate engines" ), messageBean, playerInTurn.getNickname() );
        send(messageBean);

        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_ENGINES);
    }

    /**
     * Advances the current player's position based on their calculated engine power
     * and logs relevant events. If the game is of level two, a player may lose the
     * game if zero engine power is declared.
     */
    private void stepForward() {
        MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
        //Calculates the engine power of the player
        int enginePower = playerInTurn.getShip().calculateEnginePower();

        //If the player declares zero engine power, he loses the game(in level two games)
        if(enginePower == 0 && !game.getIsTrial()) {

            MessageBean messageBean1 = new MessageBean();
            registerEvent(LogUtils.get(EventType.ZERO_ENGINE_POWER_LOSE), messageBean1, playerInTurn.getNickname());
            send(messageBean1);

            playerInTurn.setHasLost(true);
        }

        //Moves the player back in the flight route
        game.getFlightBoard().addPlayerPos(playerInTurn.getNickname(), enginePower);

        registerEvent(LogUtils.get(EventType.GAINED_FLIGHT_DAYS, enginePower), messageBean, playerInTurn.getNickname());
        registerEvent(LogUtils.get(EventType.DECLARED_ENGINE_POWER, enginePower), messageBean, playerInTurn.getNickname());

        messageBean.setPlayer(playerInTurn);
        messageBean.setFlightBoard(game.getFlightBoard());
        send(messageBean);
    }




}
