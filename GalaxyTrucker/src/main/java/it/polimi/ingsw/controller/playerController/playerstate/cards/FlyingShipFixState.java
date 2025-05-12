package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.message.Message;

public class FlyingShipFixState extends PlayerState {

    public FlyingShipFixState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.CS,
                "",
                "check your ship"), this::CheckShipCommand);

        initializeCommand(new CommandDefinition(CommandName.RM,
                "<x>(4-10), <y>(5-9)",
                "remove a component"), this::DeleteComponentCommand);
    }

    @Override
    protected void automaticAction() {

    }

    private void CheckShipCommand(InputCommand message) {
        if(getPlayer().getShip().checkFragmentation()){
            sendMessage("Your ship is fragmented");
        }
        else{
            sendMessage("Your ship is not fragmented anymore");
            handleTurn();
        }
    }
}
