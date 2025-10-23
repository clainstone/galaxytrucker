package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

/**
 * Represents the state in the player's finite state machine where the system calculates
 * the number of exposed connectors for a player's ship during gameplay.
 */
public class CalculatingExposedConnectorsState extends PlayerState {
/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online.
     * In case the player to whom this {@link PlayerState} belongs is offline, it waits for the player to reconnect.
     * In case the player does not reconnect after a certain amount of time has passed, this <code>PlayerState</code> ends.
     * <p>
     * to check how long it waits for the player to reconnect before ending this <code>PlayerState</code> its used longWait.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     *                                 to check how long it waits for the player to reconnect before ending this <code>PlayerState</code>
     */
    public CalculatingExposedConnectorsState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * Calculates the number of exposed connectors on a player's ship
     *
     * @param inputCommand the input command triggering the calculation of exposed connectors.
     * @see #initializeCommands()
     * @see #automaticAction()
     */
    private void calculateExposedConnectorsCommand(InputCommand inputCommand) {
        int exposedConnectors = getPlayer().getShip().getNumOfExposedConnectors();
        if (exposedConnectors == 0) {
            registerEvent(LogUtils.get(EventType.EXPOSED_CONNECTORS_CALCULATION, exposedConnectors), messageBean);
            sendMessage(null, true);
            handleTurn();
        } else {

            //Moves back the player
            game.getFlightBoard().addPlayerPos(getPlayer().getNickname(), -exposedConnectors);
            registerEvent(LogUtils.get(EventType.EXPOSED_CONNECTORS_CALCULATION, exposedConnectors), messageBean);
            registerEvent(LogUtils.get(EventType.LOSING_FLIGHT_DAYS, exposedConnectors), messageBean);
            messageBean.setPlayer(getPlayer());
            messageBean.setFlightBoard(game.getFlightBoard());

            sendMessage(null, true);
            handleTurn();
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes the connection command, the early land command and the C command (CalculateExposedConnectorsCommand)
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.CALC,
                "",
                "calculate"), this::calculateExposedConnectorsCommand);
    }

    /**
     * Executes StopActivating command after a delay of 2 seconds.
     * it Happens only if the player is disconnected or crashed.
     */
    @Override
    protected void automaticAction() {
        longWait();

        calculateExposedConnectorsCommand(null);
    }
}
