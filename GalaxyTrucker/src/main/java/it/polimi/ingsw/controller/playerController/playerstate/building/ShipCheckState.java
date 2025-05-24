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

/**
 * Represents the state of a player who is in the process of checking their ship during the game.
 */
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


    /**
     * Executes the command to check the validity of the current player's ship.

     * @param inputCommand The input command that triggered the ship check action.
     */
    private void CheckShipCommand(InputCommand inputCommand) {

        //Check the ship
        game.getShipByPlayer(getPlayer()).checkShip();
        messageBean.setPlayer(getPlayer());

        //If the ship is correct, go to the next state to populate the ship
        if(game.getShipByPlayer(getPlayer()).isErrorListEmpty()){
            sendMessage("Ship check successful");
            playerFiniteStateMachine.transition(PlayerStateName.POPULATING_SHIP);
        }
        else{
            sendMessage("Ship check failed");
            playerFiniteStateMachine.transition(PlayerStateName.BUILDING_SHIP_FIX);
        }
    }
}
