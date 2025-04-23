package it.polimi.ingsw.model.FiniteStateMachine.playerstate.building;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.FiniteStateMachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.PlayerState;

public class ShipCheckState extends PlayerState {

    public ShipCheckState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("SHIP_CHECK");
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        grantCommand("CHECK_SHIP", this::CheckShipCommand);
        messageBean.addCommand("CHECK_SHIP");
        messageBean.setPrompt("Type the command to check your ship");
        send(messageBean);
    }

    private void CheckShipCommand(InputMessage inputMessage) {
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        Ship ship = getShip();
        ship.checkShip();
        if(ship.getErrorMap().isEmpty()){
            playerFiniteStateMachine.transition(new ShipPopulatingState(game, playerFiniteStateMachine));
        }
        else{
            playerFiniteStateMachine.transition(new ShipFixState(game, playerFiniteStateMachine));
        }
    }
}
