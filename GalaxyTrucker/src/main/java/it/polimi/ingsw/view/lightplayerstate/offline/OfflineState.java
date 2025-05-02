package it.polimi.ingsw.view.lightplayerstate.offline;

import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.PlayerView;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;

public class OfflineState extends LightPlayerState {

    public OfflineState(PlayerView playerView, CommandRegistry commandRegistry) {
        super(playerView, commandRegistry);
        //altro


    }

    @Override
    protected void initializeLocalCommands() {

    }
}
