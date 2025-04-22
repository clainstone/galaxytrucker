package it.polimi.ingsw.model.finitestatemachine.playerstate.building;

import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.finitestatemachine.playerstate.PlayerState;

import java.util.ArrayList;

public class ShipPopulatingState extends PlayerState {
    private ArrayList<Cabin> cabins;
    private int indexOfCurrentAnalysedCabin;

    public ShipPopulatingState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("SHIP_POPULATING");

    }
}
