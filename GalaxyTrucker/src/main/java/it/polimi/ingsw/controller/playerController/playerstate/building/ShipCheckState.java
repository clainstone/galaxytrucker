package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

/**
 * The ShipCheckState class represents the state of a player when they are checking
 * errors of their ship in the game.
 */
public class ShipCheckState extends PlayerState {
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
    public ShipCheckState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes already present commands of connection,early land command and CS command.
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.CHECK,
                "",
                "check ship"), this::CheckShipCommand);
        if (!game.getIsTrial()) {
            initializeCommand(new CommandDefinition(CommandName.TIMER, "", "start the timer"), this::StartNewTimerCommandAfterRocketPlacing);
        }
    }

    /**
     * executes the shipcheck command
     * it happens only if the player is disconnected or crashed.
     */
    @Override
    protected void automaticAction() {
        longWait();

        CheckShipCommand(null);
    }

}
