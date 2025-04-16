package it.polimi.ingsw.model.finitestatemachine.playerstate.building;

import it.polimi.ingsw.model.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.visitor.TimerVisitor;

public class BuildingBusyHandState extends PlayerState {
    public BuildingBusyHandState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("BUILDING_BUSY_HAND_STATE");

    }





    public void acceptTimerVisitor(TimerVisitor timerVisitor) {
        timerVisitor.visit(this);
    }




    public void TimerCallBack() {}
}
