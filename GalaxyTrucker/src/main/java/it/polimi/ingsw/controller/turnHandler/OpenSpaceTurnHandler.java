package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;

public class OpenSpaceTurnHandler extends TurnHandler {
    Player playerInTurn;


    public OpenSpaceTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        stepForward();

        String nextPlayer = game.getFlightBoard().getNextPlayer(playerInTurn.getNickname());
        if(nextPlayer != null) {
            playerInTurn = game.getPlayerByNickname(nextPlayer);
            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_ENGINES);
        }
        else{
            MessageBean messageBean = new MessageBean();
            messageBean.setPrompt("All players have been moved forward");
            sendToAll(messageBean);
            coreFunction();
        }
    }

    @Override
    public void start() {
        String firstPlayer = game.getFlightBoard().getFirstPlayer();
        playerInTurn = game.getPlayerByNickname(firstPlayer);

        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_ENGINES);
    }

    private void stepForward() {
        int enginePower = playerInTurn.getShip().calculateEnginePower();

        //If the player declares zero engine power, he loses the game(in level two games)
        if(enginePower == 0 && !game.getIsTrial()) {
            playerInTurn.setHasLost(true);
        }
        game.getFlightBoard().addPlayerPos(playerInTurn.getNickname(), enginePower);

        MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
        messageBean.setPlayer(playerInTurn);
        messageBean.setFlightBoard(game.getFlightBoard());
        messageBean.setPrompt("You moved forward of"  + enginePower + " positions");
        send(messageBean);
    }




}
