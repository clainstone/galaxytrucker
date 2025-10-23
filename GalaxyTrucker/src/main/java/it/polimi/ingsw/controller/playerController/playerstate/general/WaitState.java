package it.polimi.ingsw.controller.playerController.playerstate.general;

import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

/**
 * this class represents the player's Wait State.
 */
public class WaitState extends PlayerState {
/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     */
    public WaitState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    protected void initializeCommands() {
        super.initializeCommands();
    }

    @Override
    protected void automaticAction() {

    }
}
