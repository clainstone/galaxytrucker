package it.polimi.ingsw.visitor;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.finitestatemachine.playerstate.building.BuildingBusyHandState;
import it.polimi.ingsw.finitestatemachine.playerstate.building.BuildingEmptyHandState;

public class TimerVisitor {

    public void visit(BuildingBusyHandState buildingBusyHandState) {
        buildingBusyHandState.TimerCallBack();
    }

    public void visit(BuildingEmptyHandState buildingEmptyHandState) {buildingEmptyHandState.TimerCallBack();}

    public void visit(PlayerState playerState) {
        MessageBean messageBean = new MessageBean();
    }

}
