package it.polimi.ingsw.view.lightplayerstate.offline;

import it.polimi.ingsw.network.NetworkTechnology;
import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.PlayerView;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;

public class ChooseNetworkTechnology extends LightPlayerState {


    public ChooseNetworkTechnology(PlayerView playerView, CommandRegistry commandRegistry) {
        super(playerView, commandRegistry);
    }

    @Override
    protected void initializeLocalCommands() {

    }
}
