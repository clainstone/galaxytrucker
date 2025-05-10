package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

public class ShipCheckState extends PlayerState {

    public ShipCheckState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.CS,
                "",
                "check your ship"), this::CheckShipCommand);
    }

    @Override
    protected void automaticAction() {
        CheckShipCommand(null);
    }

    private void CheckShipCommand(InputCommand inputCommand) {
        game.getShipByPlayer(getPlayer()).checkShip();
        messageBean.setPlayer(getPlayer());
        if(game.lossCheck(getPlayer())) {
           getPlayer().setHasLost(true);
           sendMessage("You are going to lose");
           gameController.handleTurn();

           //Then the turn handler handles how to defeat this player
           playerFiniteStateMachine.transition(PlayerStateName.WAIT);
        }
        if(game.getShipByPlayer(getPlayer()).getErrorMap().isEmpty()){
            sendMessage("Ship check successful");
            playerFiniteStateMachine.transition(PlayerStateName.POPULATING_SHIP);
        }
        else{
            sendMessage("Ship check failed");
            playerFiniteStateMachine.transition(PlayerStateName.BUILDING_SHIP_FIX);
        }
    }
}
