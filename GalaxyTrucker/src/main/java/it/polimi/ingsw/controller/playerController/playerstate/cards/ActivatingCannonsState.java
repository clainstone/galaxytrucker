package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

public class ActivatingCannonsState extends PlayerState {

    public ActivatingCannonsState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.AC,
                "<xCannon>(4-10), <yCannon>(5-9), <xBattery>(4-10), <yBattery>(5-9)",
                "activate your cannons"), this::activateCannonCommand);
        initializeCommand(new CommandDefinition(CommandName.ST,
                "",
                "stop activating your cannons"), this::stopActivatingCannons);
    }
    

    
    private void stopActivatingCannons(InputCommand command) {
        sendMessage("You stopped activating your cannons");
        handleTurn();
    }

    @Override
    protected void automaticAction() {

    }
}
