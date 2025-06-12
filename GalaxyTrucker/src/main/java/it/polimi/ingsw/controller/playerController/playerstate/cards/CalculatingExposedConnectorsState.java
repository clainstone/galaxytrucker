package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;

/**
 * Represents the state in the player's finite state machine where the system calculates
 * the number of exposed connectors for a player's ship during gameplay.
 */
public class CalculatingExposedConnectorsState extends PlayerState {

    public CalculatingExposedConnectorsState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.C,
                "",
                "calculate"), this::calculateExposedConnectorsCommand);
    }

    /**
     * Calculates the number of exposed connectors on a player's ship
     * @param inputCommand the input command triggering the calculation of exposed connectors.
     */
    private void calculateExposedConnectorsCommand(InputCommand inputCommand) {
        int exposedConnectors = getPlayer().getShip().getNumOfExposedConnectors();
        if(exposedConnectors == 0) {
            registerEvent(LogUtils.get(EventType.EXPOSED_CONNECTORS_CALCULATION, exposedConnectors), messageBean);
            sendMessage("You have no exposed connectors");
            handleTurn();
        }
        else{

            //Moves back the player
            game.getFlightBoard().addPlayerPos(getPlayer().getNickname(), -exposedConnectors);
            registerEvent(LogUtils.get(EventType.EXPOSED_CONNECTORS_CALCULATION, exposedConnectors), messageBean);
            registerEvent(LogUtils.get(EventType.LOSING_FLIGHT_DAYS, exposedConnectors), messageBean);
            messageBean.setPlayer(getPlayer());
            messageBean.setFlightBoard(game.getFlightBoard());

            sendMessage("You have" + exposedConnectors+ "exposed connectors so you lost" + exposedConnectors +"days");
            handleTurn();
        }
    }


    @Override
    protected void automaticAction() {
        longWait();

        calculateExposedConnectorsCommand(null);
    }
}
