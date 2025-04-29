package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.controller.playerController.playerstate.general.LostState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;

public class ShipCheckState extends PlayerState {

    public ShipCheckState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        MessageBean messageBean = new MessageBean(getPlayer());
        setName("SHIP_CHECK" ,messageBean);
        grantCommand("CHECK_SHIP", this::CheckShipCommand);
        messageBean.addCommand("CHECK_SHIP");
        messageBean.setPrompt("Type the command to check your ship");
        send(messageBean);
    }

    private void CheckShipCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        Ship ship = getShip();
        ship.checkShip();
        /*
        Checks if this player should be eliminated or not. This can happen in this state for example if a player removes
        all cabins in his ship.
         */
        if(lossCheck()){
            playerFiniteStateMachine.transition(new LostState(game, playerFiniteStateMachine));
            return;
        }
        if(ship.getErrorMap().isEmpty()){
            playerFiniteStateMachine.transition(new ShipPopulatingState(game, playerFiniteStateMachine));
            return;
        }
        else{
            playerFiniteStateMachine.transition(new ShipFixState(game, playerFiniteStateMachine));
            return;
        }
    }
}
