package it.polimi.ingsw.model.FiniteStateMachine.playerstate.building;

import it.polimi.ingsw.model.FiniteStateMachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

public class BuildingEmptyHandStateTrial extends PlayerState {
    public BuildingEmptyHandStateTrial(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("BUILDING_STATE");

        if (isSuperUser()) ;
    }




}
