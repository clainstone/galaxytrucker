
package it.polimi.ingsw.visitor;



import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard.ChoosingPlanetState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.Player.Player;

/** @author Alessandro Palliccia
 * Implementation of the visitor pattern. Every visit method overload implementation is specific to a single kind
 * of Card. In particular every implementation of visit change the state of a player to the starter one of the given Card's logic
 */
@JsonIgnoreProperties(value = { "game" })

public class CardVisitor {
    private Game game;
    public CardVisitor(Game game) {
        this.game = game;
    }

    public void visit(AbandonedShipCard card) {

    }

    public void visit(AbandonedStationCard card) {

    }

    public void visit(CombatZoneCard card) {

    }

    public void visit(EpidemicCard card) {

    }

    public void visit(MeteorCard card) {

    }

    public void visit(OpenSpaceCard card) {

    }

    public void visit(PiratesCard card) {

    }

    public void visit(PlanetCard card) {
        Player firstPlayer = game.getFlightRoute().getFirstPlayer();
        synchronized (firstPlayer) {
            PlayerFiniteStateMachine playerFiniteStateMachine = firstPlayer.getFiniteStateMachine();
            playerFiniteStateMachine.transition(new ChoosingPlanetState(game, playerFiniteStateMachine));
        }
    }

    public void visit(SlaversCard card) {

    }

    public void visit(SmugglersCard card) {

    }
    public void visit(StardustCard card) {

    }

    public void visit(SabotageCard card) {

    }







}
