package it.polimi.ingsw.model.finitestatemachine.playerstate.building;

import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.finitestatemachine.playerstate.PlayerState;

public class PlacingRocketState extends PlayerState {
    public PlacingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("BUILDING_EMPTY_HAND_STATE");



    }

}
