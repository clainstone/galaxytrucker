package it.polimi.ingsw.visitor;

import it.polimi.ingsw.model.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.model.finitestatemachine.playerstate.building.BusyHandState;
import it.polimi.ingsw.model.finitestatemachine.playerstate.building.EmptyHandState;

public class TimerVisitor {



    public TimerVisitor() {
    }

    public void visit(BusyHandState busyHandState) {
        busyHandState.TimerCallBack();
    }

    public void visit(EmptyHandState emptyHandState) {
        emptyHandState.TimerCallBack();}

    public void visit(PlayerState playerState) {
        playerState.TimerCallBack();
    }

}
