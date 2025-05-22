package it.polimi.ingsw.controller.visitor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.dto.dto.Card.PenaltyDTO;
import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.DtoStateConvertible;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.Goods.Goods;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * A visitor class designed to extract specific attributes from various Card subtypes.
 * It implements the Visitor pattern. When a Card object accepts this visitor,
 * the corresponding visit method is called, populating the visitor's fields
 * with attributes extracted from that Card.
 * This is usually used to store information about the current card.
 */
@JsonIgnoreProperties(value = {" penaltyList"})
public class AttributeExtractorVisitor implements Serializable, DtoTransformingCloneable, DtoStateConvertible {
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

    @Override
    public AttributeExtractorVisitor clone() {
        try {
            toDTO();

            AttributeExtractorVisitor clone = (AttributeExtractorVisitor) super.clone();
            clone.name = this.name;
            clone.level = this.level;
            clone.isTrialRunCard = this.isTrialRunCard;
            clone.uniqueID = this.uniqueID;
            clone.lostDays = this.lostDays;
            clone.gainedCredits = this.gainedCredits;
            clone.lostCrewMembers = this.lostCrewMembers;
            clone.requiredCannonStrength = this.requiredCannonStrength;
            clone.requiredCrewMembers = this.requiredCrewMembers;
            clone.lostGoods = this.lostGoods;
            if (planetList != null) clone.planetList = new ArrayList<>(this.planetList);
            if (criterionList != null) clone.criterionList = new ArrayList<>(this.criterionList);
            if (this.penaltyListDTO != null)
                clone.penaltyListDTO = this.penaltyListDTO.stream().map(PenaltyDTO::clone).collect(Collectors.toCollection(ArrayList::new));
            if (shotsList != null) clone.shotsList = new ArrayList<>(this.shotsList);
            if (meteorList != null) clone.meteorList = new ArrayList<>(this.meteorList);
            if (goodsList != null) clone.goodsList = new ArrayList<>(this.goodsList);
            return clone;

        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public void toDTO() {
        if (penaltyList != null) {
            penaltyListDTO = penaltyList.stream().map(Penalty::getDTO).collect(Collectors.toCollection(ArrayList::new));
        }
    }

    @Override
    public void toEntity() {
        if (penaltyListDTO != null) {
            penaltyList = penaltyListDTO.stream().map(PenaltyDTO::getEntity).collect(Collectors.toCollection(ArrayList::new));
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
        this.criterionList = new ArrayList<>();
        this.criterionList.add(combatZoneCard.getFirstCriterion());
        this.criterionList.add(combatZoneCard.getSecondCriterion());
        this.criterionList.add(combatZoneCard.getThirdCriterion());
        this.penaltyList = new ArrayList<>();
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
