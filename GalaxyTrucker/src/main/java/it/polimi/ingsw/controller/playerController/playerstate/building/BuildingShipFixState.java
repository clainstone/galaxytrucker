package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

/**
 * Represents the state of a player who is in the process of fixing their ship during gameplay.
 * This state allows players to perform specific actions: checking their ship and removing components from it.
 */
public class BuildingShipFixState extends PlayerState {

    public BuildingShipFixState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands() {
        super.initializeCommands();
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
}
