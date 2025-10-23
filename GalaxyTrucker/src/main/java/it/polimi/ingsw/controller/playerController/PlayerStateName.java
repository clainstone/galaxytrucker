package it.polimi.ingsw.controller.playerController;

import it.polimi.ingsw.client.tui.TUIClientController;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.controller.playerController.playerstate.building.*;
import it.polimi.ingsw.controller.playerController.playerstate.cards.*;
import it.polimi.ingsw.controller.playerController.playerstate.cards.meteorCard.MeteorActivatingCannonState;
import it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard.ChoosingPlanetState;
import it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard.MovingGoodsState;
import it.polimi.ingsw.controller.playerController.playerstate.general.DefeatedState;
import it.polimi.ingsw.controller.playerController.playerstate.general.EndState;
import it.polimi.ingsw.controller.playerController.playerstate.general.WaitState;
import it.polimi.ingsw.controller.playerController.playerstate.start.ChoosingRocketState;
import it.polimi.ingsw.controller.playerController.playerstate.start.StartState;
import it.polimi.ingsw.model.Game.Game;

import java.io.Serializable;

/**
 * Enum representing various states a player can be in within the application.
 * Each enum value corresponds to a specific state and provides a method to
 * create an instance of the respective {@link TUIClientController}.
 */
public enum PlayerStateName implements Serializable {

    //Offline states
    CHOOSE_NETWORK_TECHNOLOGY {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return null;
        }

        @Override
        public String getAction() {
            return "Now you can choose the network technology";
        }
    },
    CHOOSE_NICKNAME {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return null;
        }

        @Override
        public String getAction() {
            return "Now you can choose your nickname";
        }
    },


    //Lobby states
    CHOOSE_NUM_OF_PLAYERS {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return null;
        }

        @Override
        public String getAction() {
            return "Choose number of players, and type of the game";
        }
    },


    //Game states
    WAIT {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new WaitState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Wait...";
        }
    },
    CHOOSING_ROCKET {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new ChoosingRocketState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Choose the color of your rocket";
        }
    },
    START {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new StartState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Start the game";
        }
    },
    EMPTY_HAND {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new EmptyHandState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Now your hand is free";
        }
    },
    BUSY_HAND {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new BusyHandState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Now your hand is busy";
        }
    },
    CHECK_SHIP {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new ShipCheckState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Check your ship";
        }
    },
    DEFEATED {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new DefeatedState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "You already landed, you can't perform any action until the game ends";
        }
    },
    POPULATING_SHIP {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new ShipPopulatingState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Populate your ship";
        }
    },
    BUILDING_SHIP_FIX {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new BuildingShipFixState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Fix your ship";
        }
    },
    PLACING_ROCKET {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new PlacingRocketState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Place your rocket on the flight route";
        }
    },
    END {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new EndState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Your game has ended";
        }
    },
    TURN_CARD {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new TurnCardState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Turn a card";
        }
    },
    CHOOSING_PLANET {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new ChoosingPlanetState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Choose a planet";
        }
    },
    MOVING_GOODS {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new MovingGoodsState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Now you can organize your goods";
        }
    },
    ACTIVATING_CANNONS {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new ActivatingCannonsState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Activate your double cannons";
        }
    },
    METEOR_ACTIVATING_CANNONS {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new MeteorActivatingCannonState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Activate your double cannons";
        }
    },
    ACTIVATING_ENGINES {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new ActivatingEnginesState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Activate your double engines";
        }
    },
    REMOVING_CREW {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new RemovingCrewState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Remove required crew members from your ship";
        }
    },
    FLYING_SHIP_FIX {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new FlyingShipFixState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Fix your ship";
        }
    },
    ACTIVATING_SHIELDS {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new ActivatingShields(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Activate your shield";
        }
    },
    ROLL_DICE {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new RollDiceOneTimeState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Roll the dice";
        }
    },
    CHOOSING_TO_LAND {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new ChoosingToLandState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Now you can choose to land";
        }
    },
    REMOVING_GOODS {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new RemovingGoodsState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Remove your most valuable goods";
        }
    },
    REMOVING_BATTERIES {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new RemovingBatteriesState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Remove necessary batteries";
        }
    },
    CALCULATING_EXPOSED_CONNECTORS {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new CalculatingExposedConnectorsState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Calculate exposed connectors";
        }
    },
    ACCEPTING_REWARD {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new AcceptingRewardState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Decide if you want to accept the reward";
        }
    },
    REMOVING_CREW_EPIDEMIC {
        @Override
        public PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game) {
            return new RemovingCrewEpidemicState(game, playerFiniteStateMachine, this);
        }

        @Override
        public String getAction() {
            return "Remove a crew member for every cabin that is connected to another cabin";
        }
    };


/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Creates and returns a specific instance of {@link PlayerState}
     *
     * @param playerFiniteStateMachine the finite state machine associated with the player, managing state transitions
     * @param game                     the game context in which the player's state is being created
     * @return an instance of {@link PlayerState} corresponding to the current player state
     */
    public abstract PlayerState createState(PlayerFiniteStateMachine playerFiniteStateMachine, Game game);

/*================================GETTERS AREA==================================*/
    /**
     * Provides a textual description or prompt that represents the action
     * associated with a specific player state.
     *
     * @return a string containing the action description for the current player state
     */
    public abstract String getAction();
}

