package it.polimi.ingsw.model.finitestatemachine.playerstate.building;

import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.finitestatemachine.playerstate.PlayerState;

public class BuildingShipCheckState extends PlayerState {

    public BuildingShipCheckState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("SHIP_CHECK");


    }
}
