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
 * The ActivatingCannonsState class represents a specific state in a player's turn where the player is allowed
 * to activate his cannons.
 */
public class ActivatingCannonsState extends PlayerState {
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
    public ActivatingCannonsState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * Stops the activation of cannons for the current player.
     *
     * @param command the input command
     */
    private void stopActivatingCannons(InputCommand command) {
        registerEvent(LogUtils.get(EventType.STOP, "activating cannons"), messageBean);
        sendMessage(null, true);
        handleTurn();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes the connection commands, the early land command and the AC command (Activate Cannon) and the ST command (stop activating command).
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.AC,
                "<xCannon> <yCannon> <xBattery> <yBattery>",
                "activate cannon"), this::activateCannonCommand);
        initializeCommand(new CommandDefinition(CommandName.STOP,
                "",
                "stop activating"), this::stopActivatingCannons);
    }

    /**
     * executes the StopActivatingCommand after a delay of 2 seconds.
     * it happens only if the player is disconnected or crashed.
     */
    @Override
    protected void automaticAction() {
        longWait();

        stopActivatingCannons(null);
    }
}
