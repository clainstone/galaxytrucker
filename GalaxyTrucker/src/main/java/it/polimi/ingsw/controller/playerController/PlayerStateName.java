package it.polimi.ingsw.controller.playerController;

import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.PlayerView;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;
import it.polimi.ingsw.view.lightplayerstate.lobby.ChooseNumOfPlayers;
import it.polimi.ingsw.view.lightplayerstate.lobby.WaitLobby;
import it.polimi.ingsw.view.lightplayerstate.offline.ChooseNetworkTechnology;
import it.polimi.ingsw.view.lightplayerstate.offline.ChooseNickname;

import java.io.Serializable;

/**
 * Enum representing various states a player can be in within the application.
 * Each enum value corresponds to a specific state and provides a method to
 * create an instance of the respective {@link LightPlayerState}.
 */
public enum PlayerStateName implements Serializable {

    //Offline states
    CHOOSE_NETWORK_TECHNOLOGY {
        @Override
        public LightPlayerState createState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new ChooseNetworkTechnology(playerView, commandRegistry, this);
        }
    },
    CHOOSE_NICKNAME {
        @Override
        public LightPlayerState createState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new ChooseNickname(playerView, commandRegistry, this);
        }
    },


    //Lobby states
    CHOOSE_NUM_OF_PLAYERS {
        @Override
        public LightPlayerState createState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new ChooseNumOfPlayers(playerView, commandRegistry, this);
        }
    },
    WAIT_LOBBY {
        @Override
        public LightPlayerState createState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new WaitLobby(playerView, commandRegistry, this);
        }
    };


    /**
     * Creates and returns a new instance of a specific LightPlayerState
     * corresponding to the current PlayerStateName.
     * @param playerView      the  PlayerView instance associated with the player's view logic
     * @param commandRegistry the CommandRegistry instance managing the player's remote commands and actions
     * @return a new instance of  LightPlayerState associated with the current state
     */
    public abstract LightPlayerState createState(PlayerView playerView, CommandRegistry commandRegistry);
}

