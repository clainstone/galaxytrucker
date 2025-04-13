package it.polimi.ingsw.finitestatemachine.playerstate.building;

import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

public class BuildingStateTrial extends PlayerState {
    public BuildingStateTrial(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("BUILDING_STATE");
        waitBeforeStart();
        if (isSuperUser()) prepareContext();
    }

    @Override
    public void prepareContext() {

    }

    @Override
    public void changeContext() {

    }

    @Override
    public void waitBeforeTransition() {

    }

    @Override
    public void waitBeforeStart() {

    }
}
