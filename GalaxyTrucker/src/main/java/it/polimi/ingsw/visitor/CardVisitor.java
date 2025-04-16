<<<<<<<< HEAD:GalaxyTrucker/src/main/java/it/polimi/ingsw/visitor/CardVisitor.java
package it.polimi.ingsw.visitor;
========
package it.polimi.ingsw.model.card;
>>>>>>>> newbranchPietro:GalaxyTrucker/src/main/java/it/polimi/ingsw/model/card/Visitor.java
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.model.Game.Game;

/** @author Alessandro Palliccia
 * Implementation of the visitor pattern. Every visit method overload implementation is specific to a single kind
 * of card. In particular every implementation of visit change all the current firstLevelStates of players to assign
 * a new one specific to the card just drawn.
 */
@JsonIgnoreProperties(value = { "game" })
<<<<<<<< HEAD:GalaxyTrucker/src/main/java/it/polimi/ingsw/visitor/CardVisitor.java
public class CardVisitor {
    private Game game;
    public CardVisitor(Game game) {
========
public class Visitor {
    private final Game game;
    public Visitor(Game game) {
>>>>>>>> newbranchPietro:GalaxyTrucker/src/main/java/it/polimi/ingsw/model/card/Visitor.java
        this.game = game;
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

    public Game getGame(){
        return game;
    }

}
