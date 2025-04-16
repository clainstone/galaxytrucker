package it.polimi.ingsw.visitor;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.model.finitestatemachine.playerstate.building.BuildingBusyHandState;
import it.polimi.ingsw.model.finitestatemachine.playerstate.building.BuildingEmptyHandState;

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
