package it.polimi.ingsw.visitor;

import it.polimi.ingsw.model.FiniteStateMachine.playerstate.PlayerState;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.building.BuildingBusyHandState;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.building.BuildingEmptyHandState;

public class TimerVisitor {



    public TimerVisitor() {
    }

    public void visit(BuildingBusyHandState buildingBusyHandState) {
        buildingBusyHandState.TimerCallBack();
    }

    public void visit(BuildingEmptyHandState buildingEmptyHandState) {buildingEmptyHandState.TimerCallBack();}

    public void visit(PlayerState playerState) {
        playerState.TimerCallBack();
    }

}
