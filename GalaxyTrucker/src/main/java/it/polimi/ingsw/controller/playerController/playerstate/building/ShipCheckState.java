package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;

/**
 * The ShipCheckState class represents the state of a player when they are checking
 * errors of their ship in the game.
 */
public class ShipCheckState extends PlayerState {

    public ShipCheckState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * initializes already present commands of connection,early land command and CS command.
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.CHECK,
                "",
                "check ship"), this::CheckShipCommand);
    }

    /**
     * executes the shipcheck command
     */
    @Override
    protected void automaticAction() {
        longWait();

        CheckShipCommand(null);
    }

}
