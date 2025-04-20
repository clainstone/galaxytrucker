package it.polimi.ingsw.model.finitestatemachine.playerstate.building;

import it.polimi.ingsw.model.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

public class BuildingEmptyHandStateTrial extends PlayerState {
    public BuildingEmptyHandStateTrial(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("BUILDING_STATE");

        if (isSuperUser()) ;
    }




}
