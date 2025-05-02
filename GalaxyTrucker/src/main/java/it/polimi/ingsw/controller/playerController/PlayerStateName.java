package it.polimi.ingsw.controller.playerController;

import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.PlayerView;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;
import it.polimi.ingsw.view.lightplayerstate.lobby.ChooseNumOfPlayers;
import it.polimi.ingsw.view.lightplayerstate.lobby.WaitLobby;
import it.polimi.ingsw.view.lightplayerstate.offline.ChooseNetworkTechnology;
import it.polimi.ingsw.view.lightplayerstate.offline.ChooseNickname;

/**
 * Enum representing various states a player can be in within the application.
 * Each enum value corresponds to a specific state and provides a method to
 * create an instance of the respective {@link LightPlayerState}.
 */
public enum PlayerStateName {

    //Offline states
    CHOOSE_NETWORK_TECHNOLOGY {
        @Override
        public LightPlayerState createState(PlayerView playerView, CommandRegistry commandRegistry, PlayerStateName playerStateName) {
            return new ChooseNetworkTechnology(playerView, commandRegistry, playerStateName);
        }
    },
    CHOOSE_NICKNAME {
        @Override
        public LightPlayerState createState(PlayerView playerView, CommandRegistry commandRegistry, PlayerStateName playerStateName) {
            return new ChooseNickname(playerView, commandRegistry, playerStateName);
        }
    },


    //Lobby states
    CHOOSE_NUM_OF_PLAYERS {
        @Override
        public LightPlayerState createState(PlayerView playerView, CommandRegistry commandRegistry, PlayerStateName playerStateName) {
            return new ChooseNumOfPlayers(playerView, commandRegistry, playerStateName);
        }
    },
    WAIT_LOBBY {
        @Override
        public LightPlayerState createState(PlayerView playerView, CommandRegistry commandRegistry, PlayerStateName playerStateName) {
            return new WaitLobby(playerView, commandRegistry, playerStateName);
        }
    };


    /**
     * Creates and returns a new instance of a specific LightPlayerState
     * corresponding to the current PlayerStateName.
     *
     * @param playerView      the  PlayerView instance associated with the player's view logic
     * @param commandRegistry the CommandRegistry instance managing the player's remote commands and actions
     * @param playerStateName
     * @return a new instance of  LightPlayerState associated with the current state
     */
    public abstract LightPlayerState createState(PlayerView playerView, CommandRegistry commandRegistry, PlayerStateName playerStateName);
}

