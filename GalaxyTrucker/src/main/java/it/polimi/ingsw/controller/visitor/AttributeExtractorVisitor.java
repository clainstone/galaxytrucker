package it.polimi.ingsw.controller.visitor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.Game.Game;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
/**
 * A visitor class designed to extract specific attributes from various Card subtypes.
 * It implements the Visitor pattern. When a Card object accepts this visitor,
 * the corresponding visit method is called, populating the visitor's fields
 * with attributes extracted from that Card.
 * This is usually used to store information about current the current card.
 */
@JsonIgnoreProperties(value = {"game"})
public class AttributeExtractorVisitor implements Serializable {
    private transient Game game;
    private String name;
    private CardLevel level;
    private boolean isTrialRunCard;
    private String uniqueID;
    private int lostDays;
    private int gainedCredits;
    private int lostCrewMembers;
    private int requiredCannonStrength;
    private int requiredCrewMembers;
    private int lostGoods;
    private ArrayList<Planet> planetList;


    public AttributeExtractorVisitor(Game game) {
        this.game = game;
    }

    public void visit(PlanetCard planetCard) {
        this.name = planetCard.getName();
        this.level = planetCard.getLevel();
        this.uniqueID = planetCard.getUniqueID();
        this.isTrialRunCard = planetCard.isTrialRunCard();
        this.lostDays = planetCard.getLostDays().get();
        this.planetList = planetCard.getPlanets();
        GameContextBean gameContextBean = game.getGameContextBean();
        synchronized (gameContextBean) {
            HashMap<Integer, Planet> remainingPlanet = new HashMap<>();
            int i=0;
            for(Planet planet : planetList) {
                remainingPlanet.put(i, planet);
                i++;
            }
            gameContextBean.setRemainingPlanet(remainingPlanet);
        }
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

    public void visit(SlaversCard card) {

    }

    public void visit(SmugglersCard card) {

    }
    public void visit(StardustCard card) {

    }

    public void visit(SabotageCard card) {

    }

    //altri visit

    //-------------

    public String getName(){
        return name;
    }

    public CardLevel getLevel(){
        return level;
    }

    public boolean isTrialRunCard(){
        return isTrialRunCard;
    }

    public String getUniqueID(){
        return uniqueID;
    }

    public int getLostDays(){
        return lostDays;
    }

    public ArrayList<Planet> getPlanetList(){
        return planetList;
    }


}
