package it.polimi.ingsw.controller.playerController.playerstate.general;

import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

public class DefeatedState extends PlayerState {
/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online.
     * it sets the player's event to DEFEATED, and then it sends the message.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     */
    public DefeatedState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);

        registerEvent(LogUtils.get(EventType.DEFEATED), messageBean);
        sendMessage(null, false);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes the PlayerState's default commands.
     */
    @Override
    protected void initializeCommands() {
        super.initializeCommands();
    }

    @Override
    protected void automaticAction() {

    }
}
