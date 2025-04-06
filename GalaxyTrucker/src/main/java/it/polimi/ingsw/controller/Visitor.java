package it.polimi.ingsw.controller;
import it.polimi.ingsw.model.card.*;

public class Visitor {
    private GameController gameController;
    public Visitor(GameController gameController) {
        this.gameController = gameController;
    }
    public void visit(AbandonedShipCard card){

    }

    public void visit(AbandonedStationCard card){

    }

    public void visit(CombatZoneCard card){

    }

    public void visit(EpidemicCard card){

    }

    public void visit(MeteorCard card){

    }

    public void visit(OpenSpaceCard card){

    }

    public void visit(PiratesCard card){

    }

    public void visit(PlanetCard card){

    }

    public void visit(SabotageCard card){

    }

    public void visit(SlaversCard card){

    }

    public void visit(SmugglersCard card){

    }

    public void visit(StardustCard  card){

    }

    public GameController getGameController() {
        return gameController;
    }


}
