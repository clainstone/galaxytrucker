package it.polimi.ingsw.view.lightplayerstate.wait;

import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.PlayerView;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;

public class WaitStateLight extends LightPlayerState {

    public WaitStateLight(PlayerView playerView, CommandRegistry commandRegistry, PlayerStateName playerStateName) {
        super(playerView, commandRegistry, playerStateName);

    }

    @Override
    protected void initializeLocalCommands() {}

}
