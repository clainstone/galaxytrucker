package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

public class CalculatingExposedConnectorsState extends PlayerState {

    public CalculatingExposedConnectorsState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.C,
                "",
                "calculate your exposed connectors"), this::calculateExposedConnectorsCommand);
    }

    private void calculateExposedConnectorsCommand(InputCommand inputCommand) {
        int exposedConnectors = getPlayer().getShip().getNumOfExposedConnectors();
        if(exposedConnectors == 0) {
            sendMessage("You have no exposed connectors");
            handleTurn();
        }
        else{
            game.getFlightBoard().addPlayerPos(getPlayer().getNickname(), -exposedConnectors);
            messageBean.setPlayer(getPlayer());
            messageBean.setFlightBoard(game.getFlightBoard());

            sendMessage("You have exposed connectors " + exposedConnectors+ "so you lost" + exposedConnectors +"days");
            handleTurn();
        }
    }


    @Override
    protected void automaticAction() {

    }
}
