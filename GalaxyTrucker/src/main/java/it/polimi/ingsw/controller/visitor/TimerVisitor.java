package it.polimi.ingsw.controller.visitor;

import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.controller.playerController.playerstate.building.BusyHandState;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandState;

public class TimerVisitor {


    public TimerVisitor() {
    }

    public void visit(BusyHandState busyHandState) {
        busyHandState.TimerCallBack();
    }

    public void visit(EmptyHandState emptyHandState) {
        emptyHandState.TimerCallBack();
    }

    public void visit(PlayerState playerState) {
        playerState.TimerCallBack();
    }

}
