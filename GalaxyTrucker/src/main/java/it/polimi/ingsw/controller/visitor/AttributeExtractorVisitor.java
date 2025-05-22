package it.polimi.ingsw.controller.visitor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.dto.dto.Card.PenaltyDTO;
import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Goods.Goods;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A visitor class designed to extract specific attributes from various Card subtypes.
 * It implements the Visitor pattern. When a Card object accepts this visitor,
 * the corresponding visit method is called, populating the visitor's fields
 * with attributes extracted from that Card.
 * This is usually used to store information about the current card.
 */
@JsonIgnoreProperties(value = {" penaltyList"})
public class AttributeExtractorVisitor implements Serializable {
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
    private ArrayList<Criterion> criterionList;
    private transient ArrayList<Penalty> penaltyList;
    private ArrayList<PenaltyDTO> penaltyListDTO;
    private ArrayList<CannonFire> shotsList;
    private ArrayList<Meteor> meteorList;
    private ArrayList<Goods> goodsList;

    public AttributeExtractorVisitor() {

    }

    public void toDTO() {
        if (penaltyList != null) {
            penaltyListDTO = new ArrayList<>();
            for (Penalty penalty : penaltyList) {
                penaltyListDTO.add(penalty.toDTO());
            }
        }
    }

    public void toEntity() {
        if (penaltyListDTO != null) {
            penaltyList = new ArrayList<>();
            for (PenaltyDTO penaltyDTO : penaltyListDTO) {
                penaltyList.add(penaltyDTO.toEntity());
            }
        }
    }

    public void visit(PlanetCard planetCard) {
        this.name = planetCard.getName();
        this.level = planetCard.getLevel();
        this.uniqueID = planetCard.getUniqueID();
        this.isTrialRunCard = planetCard.isTrialRunCard();
        this.lostDays = planetCard.getLostDays().get();
        this.planetList = planetCard.getPlanets();
    }

    public void visit(AbandonedShipCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.isTrialRunCard = card.isTrialRunCard();
        this.gainedCredits = card.getGainedCredits().get();
        this.lostCrewMembers = card.getLostCrewMembers().get();
        this.lostDays = card.getLostDays().get();
    }

    public void visit(AbandonedStationCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.isTrialRunCard = card.isTrialRunCard();
        this.requiredCrewMembers = card.getRequiredCrewMembers().get();
        this.lostDays = card.getLostDays().get();
        this.goodsList = card.getGoodsList();
    }

    public void visit(CombatZoneCard combatZoneCard) {
        this.name = combatZoneCard.getName();
        this.level = combatZoneCard.getLevel();
        this.uniqueID = combatZoneCard.getUniqueID();
        this.isTrialRunCard = combatZoneCard.isTrialRunCard();
        this.criterionList.add(combatZoneCard.getFirstCriterion());
        this.criterionList.add(combatZoneCard.getSecondCriterion());
        this.criterionList.add(combatZoneCard.getThirdCriterion());
        this.penaltyList.add(combatZoneCard.getFirstPenalty());
        this.penaltyList.add(combatZoneCard.getSecondPenalty());
        this.penaltyList.add(combatZoneCard.getThirdPenalty());
    }

    public void visit(EpidemicCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.isTrialRunCard = card.isTrialRunCard();
    }

    public void visit(MeteorCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.isTrialRunCard = card.isTrialRunCard();
        this.meteorList = card.getMeteorsList();
    }

    public void visit(OpenSpaceCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.isTrialRunCard = card.isTrialRunCard();
    }

    public void visit(PiratesCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.isTrialRunCard = card.isTrialRunCard();
        this.requiredCannonStrength = card.getRequiredCannonStrength().get();
        this.gainedCredits = card.getGainedCredits().get();
        this.lostDays = card.getLostDays().get();
        this.shotsList = card.getShotsList();
    }

    public void visit(SlaversCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.isTrialRunCard = card.isTrialRunCard();
        this.gainedCredits = card.getGainedCredits().get();
        this.lostDays = card.getLostDays().get();
        this.requiredCannonStrength = card.getRequiredCannonStrength().get();
        this.lostCrewMembers = card.getLostCrewMembers().get();
    }

    public void visit(SmugglersCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.isTrialRunCard = card.isTrialRunCard();
        this.requiredCannonStrength = card.getRequiredCannonStrength().get();
        this.lostGoods = card.getLostGoods().get();
        this.goodsList = card.getGoodsList();
        this.lostDays = card.getLostDays().get();
    }

    public void visit(StardustCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.isTrialRunCard = card.isTrialRunCard();
    }

    public void visit(SabotageCard card) {

    }

    //altri visit

    //-------------

    public String getName() {
        return name;
    }

    public CardLevel getLevel() {
        return level;
    }

    public boolean isTrialRunCard() {
        return isTrialRunCard;
    }

    public String getUniqueID() {
        return uniqueID;
    }

    public int getLostDays() {
        return lostDays;
    }

    public ArrayList<Planet> getPlanetList() {
        return planetList;
    }

    public ArrayList<Criterion> getCriterionList() {
        return criterionList;
    }

    public ArrayList<Penalty> getPenaltyList() {
        return penaltyList;
    }

    public ArrayList<Meteor> getMeteorList() {
        return meteorList;
    }

    public int getLostCrewMembers() {
        return lostCrewMembers;
    }

    public int getCredits() {
        return gainedCredits;
    }

    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }

    public int getRequiredCrewMembers() {
        return requiredCrewMembers;
    }

    public int getRequireCannonStrength() {
        return requiredCannonStrength;
    }

    public int getLostGoods() {
        return lostGoods;
    }

    public ArrayList<CannonFire> getShotsList() {
        return shotsList;
    }

}
