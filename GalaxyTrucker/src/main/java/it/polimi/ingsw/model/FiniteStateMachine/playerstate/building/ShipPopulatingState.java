package it.polimi.ingsw.model.FiniteStateMachine.playerstate.building;

import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.FiniteStateMachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.PlayerState;

import java.util.ArrayList;

public class ShipPopulatingState extends PlayerState {
    private ArrayList<Cabin> cabins;
    private int indexOfCurrentAnalysedCabin;

    public ShipPopulatingState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("SHIP_POPULATING");

    }
}
