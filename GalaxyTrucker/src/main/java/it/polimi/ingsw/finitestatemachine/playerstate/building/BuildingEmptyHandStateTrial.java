package it.polimi.ingsw.finitestatemachine.playerstate.building;

import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

public class BuildingEmptyHandStateTrial extends PlayerState {
    public BuildingEmptyHandStateTrial(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("BUILDING_STATE");

        if (isSuperUser()) ;
    }




}
