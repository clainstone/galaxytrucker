package it.polimi.ingsw.controller.visitor;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.turnHandler.*;
import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.Game.Game;

/**
 * @author Alessandro Palliccia
 * Implementation of the visitor pattern. Every visit method overload implementation is specific to a single kind
 * of Card. In particular every implementation of visit change the state of a player to the starter one of the given Card's logic
 */
@JsonIgnoreProperties(value = {"game"})

public class CardVisitor {
    private Game game;
    private GameController gameController;

/*================================CONSTRUCTORS AREA==================================*/
    public CardVisitor(Game game, GameController gameController) {
        this.game = game;
        this.gameController = gameController;
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Activates the Abandoned Ship encounter logic by setting the appropriate turn handler.
     *
     * @param card the Abandoned Ship card being processed
     * @see AbandonedShipTurnHandler
     */
    public void visit(AbandonedShipCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new AbandonedShipTurnHandler(gameController, turnHandlerContainer));
    }

    /**
     * Activates the Abandoned Station encounter logic by setting the appropriate turn handler.
     *
     * @param card the Abandoned Station card being processed
     * @see AbandonedStationTurnHandler
     */
    public void visit(AbandonedStationCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new AbandonedStationTurnHandler(gameController, turnHandlerContainer));
    }

    /**
     * Activates the Combat zone encounter logic by setting the appropriate turn handler.
     *
     * @param card the combat zone card being processed
     * @see CombatZoneTurnHandler
     */
    public void visit(CombatZoneCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new CombatZoneTurnHandler(gameController, turnHandlerContainer));
    }

    /**
     * Activates the Epidemic Card encounter logic by setting the appropriate turn handler.
     *
     * @param card the Epidemic card being processed
     * @see EpidemicTurnHandler
     */
    public void visit(EpidemicCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new EpidemicTurnHandler(gameController, turnHandlerContainer));
    }

    /**
     * Activates the Meteor Card encounter logic by setting the appropriate turn handler.
     *
     * @param card the Meteor card being processed
     * @see MeteorCardTurnHandler
     */
    public void visit(MeteorCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new MeteorCardTurnHandler(gameController, turnHandlerContainer));
    }

    /**
     * Activates the Open Space card encounter logic by setting the appropriate turn handler.
     *
     * @param card the Open space card being processed
     * @see OpenSpaceTurnHandler
     */
    public void visit(OpenSpaceCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new OpenSpaceTurnHandler(gameController, turnHandlerContainer));
    }

    /**
     * Activates the Pirates Card encounter logic by setting the appropriate turn handler.
     *
     * @param card the Pirates card being processed
     * @see PiratesCardTurnHandler
     */
    public void visit(PiratesCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new PiratesCardTurnHandler(gameController, turnHandlerContainer));
    }

    /**
     * Activates the Planet Card encounter logic by setting the appropriate turn handler.
     *
     * @param card the Planet card being processed
     * @see PlanetCardTurnHandler
     */
    public void visit(PlanetCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new PlanetCardTurnHandler(gameController, turnHandlerContainer));

    }

    /**
     * Activates the Slavers Card encounter logic by setting the appropriate turn handler.
     *
     * @param card the Slavers card being processed
     * @see SlaversTurnHandler
     */
    public void visit(SlaversCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new SlaversTurnHandler(gameController, turnHandlerContainer));
    }

    /**
     * Activates the Smugglers Card encounter logic by setting the appropriate turn handler.
     *
     * @param card the Smugglers card being processed
     * @see SmugglersTurnHandler
     */
    public void visit(SmugglersCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new SmugglersTurnHandler(gameController, turnHandlerContainer));
    }

    /**
     * Activates the Stardust Card encounter logic by setting the appropriate turn handler.
     *
     * @param card the Stardust card being processed
     * @see AbandonedShipTurnHandler
     */
    public void visit(StardustCard card) {
        TurnHandlerContainer turnHandlerContainer = gameController.getTurnHandlerContainer();
        turnHandlerContainer.setTurnHandler(new StardustTurnHandler(gameController, turnHandlerContainer));
    }

    public void visit(SabotageCard card) {
    }
}
