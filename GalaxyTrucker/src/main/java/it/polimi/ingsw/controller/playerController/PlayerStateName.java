package it.polimi.ingsw.controller.playerController;

import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.controller.playerController.playerstate.building.BusyHandState;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandState;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandTrialState;
import it.polimi.ingsw.controller.playerController.playerstate.general.WaitState;
import it.polimi.ingsw.controller.playerController.playerstate.start.ChoosingRocketState;
import it.polimi.ingsw.controller.playerController.playerstate.start.StartState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.PlayerView;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;
import it.polimi.ingsw.view.lightplayerstate.building.BusyHandLightState;
import it.polimi.ingsw.view.lightplayerstate.building.EmptyHandLightState;
import it.polimi.ingsw.view.lightplayerstate.building.EmptyHandTrialLightState;
import it.polimi.ingsw.view.lightplayerstate.lobby.ChooseNumOfPlayers;
import it.polimi.ingsw.view.lightplayerstate.offline.ChooseNetworkTechnology;
import it.polimi.ingsw.view.lightplayerstate.offline.ChooseNickname;
import it.polimi.ingsw.view.lightplayerstate.start.ChoosingRocketLightState;
import it.polimi.ingsw.view.lightplayerstate.start.StartLightState;
import it.polimi.ingsw.view.lightplayerstate.wait.WaitStateLight;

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
        public LightPlayerState createLightState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new ChooseNetworkTechnology(playerView, commandRegistry, this);
        }

        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return null;
        }

        @Override
        public String getAction() {
            return "Now you can choose network technology";
        }
    },
    CHOOSE_NICKNAME {
        @Override
        public LightPlayerState createLightState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new ChooseNickname(playerView, commandRegistry, this);
        }

        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return null;
        }

        @Override
        public String getAction() {
            return "Now you can choose nickname";
        }
    },


    //Lobby states
    CHOOSE_NUM_OF_PLAYERS {
        @Override
        public LightPlayerState createLightState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new ChooseNumOfPlayers(playerView, commandRegistry, this);
        }

        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return null;
        }

        @Override
        public String getAction() {
            return "Choose number of players, and type of the game";
        }
    },
    WAIT{
        @Override
        public LightPlayerState createLightState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new WaitStateLight(playerView, commandRegistry, this);
        }

        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new WaitState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Wait...";
        }
    },
    CHOOSING_ROCKET{
        @Override
        public LightPlayerState createLightState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new ChoosingRocketLightState(playerView, commandRegistry, this);
        }

        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new ChoosingRocketState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Choose the color of your rocket";
        }
    },
    START{
        @Override
        public LightPlayerState createLightState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new StartLightState(playerView, commandRegistry, this);
        }

        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new StartState(game,playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Start the game";
        }
    },
    EMPTY_HAND{
        @Override
        public LightPlayerState createLightState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new EmptyHandLightState(playerView, commandRegistry, this);
        }

        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new EmptyHandState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Now you hand is free";
        }
    },
    EMPTY_HAND_TRIAL{
        @Override
        public LightPlayerState createLightState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new EmptyHandTrialLightState(playerView, commandRegistry, this);
        }

        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new EmptyHandTrialState(game, playerFiniteStateMachine);
        }

        @Override
        public String getAction() {
            return "Now you hand is free";
        }
    },
    BUSY_HAND{
        @Override
        public LightPlayerState createLightState(PlayerView playerView, CommandRegistry commandRegistry) {
            return new BusyHandLightState(playerView, commandRegistry, this);
        }

        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new BusyHandState(game, playerFiniteStateMachine);
        }

        @Override
        public String getAction() {
            return "Now you hand is busy";
        }
    };






    /**
     * Creates and returns a new instance of a specific LightPlayerState
     * corresponding to the current PlayerStateName.
     * @param playerView      the  PlayerView instance associated with the player's view logic
     * @param commandRegistry the CommandRegistry instance managing the player's remote commands and actions
     * @return a new instance of  LightPlayerState associated with the current state
     */
    public abstract LightPlayerState createLightState(PlayerView playerView, CommandRegistry commandRegistry);

    /**
     * Creates and returns a specific instance of {@link PlayerState}
     * @param playerFiniteStateMachine the finite state machine associated with the player, managing state transitions
     * @param game the game context in which the player's state is being created
     * @return an instance of {@link PlayerState} corresponding to the current player state
     */
    public abstract PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game);

    /**
     * Provides a textual description or prompt that represents the action
     * associated with a specific player state.
     * @return a string containing the action description for the current player state
     */
    public abstract String getAction();
}

