package it.polimi.ingsw.view.lightplayerstate.offline;

import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.PlayerView;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;

public class ChooseNickname extends LightPlayerState {

    public ChooseNickname(PlayerView playerView, CommandRegistry commandRegistry) {
        super(playerView, commandRegistry);
    }

    @Override
    protected void initializeLocalCommands() {

    }
}
