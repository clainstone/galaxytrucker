package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.model.Card.Meteor;

import java.util.ArrayList;

public class MeteorCardTurnHandler extends TurnHandler {
    private ArrayList<Meteor> meteorList;
    private int meteorIndex;

    public MeteorCardTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
        meteorList = new ArrayList<>();
        meteorIndex = -1;
    }

    @Override
    protected void handle() {

    }

    @Override
    public void start() {
        meteorCardLogic();
    }

    private void meteorCardLogic(){
        meteorIndex++;
        if(meteorIndex >= meteorList.size()){
            coreFunction();
        }
        else{

        }
    }


}
