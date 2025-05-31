
package it.polimi.ingsw.controller.visitor;



import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.turnHandler.PiratesCardTurnHandler;
import it.polimi.ingsw.controller.turnHandler.*;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Card.*;

/** @author Alessandro Palliccia
 * Implementation of the visitor pattern. Every visit method overload implementation is specific to a single kind
 * of Card. In particular every implementation of visit change the state of a player to the starter one of the given Card's logic
 */
@JsonIgnoreProperties(value = { "game" })

public class CardVisitor {
    private Game game;
    private GameController gameController;
    public CardVisitor(Game game, GameController gameController) {
        this.game = game;
        this.gameController = gameController;
    }

    public void visit(AbandonedShipCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new AbandonedShipTurnHandler(gameController, turnHandlerContainer));
    }

    public void visit(AbandonedStationCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new AbandonedStationTurnHandler(gameController, turnHandlerContainer));
    }

    public void visit(CombatZoneCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new CombatZoneTurnHandler(gameController, turnHandlerContainer));
    }

    public void visit(EpidemicCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new EpidemicTurnHandler(gameController, turnHandlerContainer));
    }

    public void visit(MeteorCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new MeteorCardTurnHandler(gameController, turnHandlerContainer));
    }

    public void visit(OpenSpaceCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new OpenSpaceTurnHandler(gameController, turnHandlerContainer));
    }

    public void visit(PiratesCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new PiratesCardTurnHandler(gameController, turnHandlerContainer));
    }

    public void visit(PlanetCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new PlanetCardTurnHandler(gameController, turnHandlerContainer));

    }

    public void visit(SlaversCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new SlaversTurnHandler(gameController, turnHandlerContainer));
    }

    public void visit(SmugglersCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new SmugglersTurnHandler(gameController, turnHandlerContainer));
    }
    public void visit(StardustCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new StardustTurnHandler(gameController, turnHandlerContainer));
    }

    public void visit(SabotageCard card) {

    }







}
