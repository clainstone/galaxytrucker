package it.polimi.ingsw.controller.visitor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.dto.dto.Card.PenaltyDTO;
import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.DtoStateConvertible;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.Goods.Goods;

import java.io.Serial;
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
    @Serial
    private static final long serialVersionUID = 1L;
    private String name;
    private CardLevel level;
    private boolean trialRunCard;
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

/*================================CONSTRUCTORS AREA==================================*/
    public AttributeExtractorVisitor() {

    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * this visit method extract the attributes printed on the card.
     *
     * @param planetCard card being process
     */
    public void visit(PlanetCard planetCard) {
        this.name = planetCard.getName();
        this.level = planetCard.getLevel();
        this.uniqueID = planetCard.getUniqueID();
        this.trialRunCard = planetCard.isTrialRunCard();
        this.lostDays = planetCard.getLostDays().get();
        this.planetList = planetCard.getPlanets();
    }

    /**
     * this visit method extract the attributes printed on the card.
     *
     * @param card AbandonedShipCard processed
     */
    public void visit(AbandonedShipCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.trialRunCard = card.isTrialRunCard();
        this.gainedCredits = card.getGainedCredits().get();
        this.lostCrewMembers = card.getLostCrewMembers().get();
        this.lostDays = card.getLostDays().get();
    }

    /**
     * this visit method extract the attributes printed on the card.
     *
     * @param card abandonedStationCard processed
     */
    public void visit(AbandonedStationCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.trialRunCard = card.isTrialRunCard();
        this.requiredCrewMembers = card.getRequiredCrewMembers().get();
        this.lostDays = card.getLostDays().get();
        this.goodsList = card.getGoodsList();
    }

    /**
     * this visit method extract the attributes printed on the card.
     *
     * @param combatZoneCard card being processed
     */
    public void visit(CombatZoneCard combatZoneCard) {
        this.name = combatZoneCard.getName();
        this.level = combatZoneCard.getLevel();
        this.uniqueID = combatZoneCard.getUniqueID();
        this.trialRunCard = combatZoneCard.isTrialRunCard();
        this.criterionList = new ArrayList<>();
        this.criterionList.add(combatZoneCard.getFirstCriterion());
        this.criterionList.add(combatZoneCard.getSecondCriterion());
        this.criterionList.add(combatZoneCard.getThirdCriterion());
        this.penaltyList = new ArrayList<>();
        this.penaltyList.add(combatZoneCard.getFirstPenalty());
        this.penaltyList.add(combatZoneCard.getSecondPenalty());
        this.penaltyList.add(combatZoneCard.getThirdPenalty());
    }

    /**
     * this visit method extract the attributes printed on the card.
     *
     * @param card epidemicCard processed
     */
    public void visit(EpidemicCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.trialRunCard = card.isTrialRunCard();
    }

    /**
     * this visit method extract the attributes printed on the card.
     *
     * @param card MeteorCard processed
     */
    public void visit(MeteorCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.trialRunCard = card.isTrialRunCard();
        this.meteorList = card.getMeteorsList();
    }

    /**
     * this visit method extract the attributes printed on the card.
     *
     * @param card OpenSpaceCard processed
     */
    public void visit(OpenSpaceCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.trialRunCard = card.isTrialRunCard();
    }

    /**
     * this visit method extract the attributes printed on the card.
     *
     * @param card PiratesCard processed
     */
    public void visit(PiratesCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.trialRunCard = card.isTrialRunCard();
        this.requiredCannonStrength = card.getRequiredCannonStrength().get();
        this.gainedCredits = card.getGainedCredits().get();
        this.lostDays = card.getLostDays().get();
        this.shotsList = card.getShotsList();
    }

    /**
     * this visit method extract the attributes printed on the card.
     *
     * @param card slaversCard processed
     */
    public void visit(SlaversCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.trialRunCard = card.isTrialRunCard();
        this.gainedCredits = card.getGainedCredits().get();
        this.lostDays = card.getLostDays().get();
        this.requiredCannonStrength = card.getRequiredCannonStrength().get();
        this.lostCrewMembers = card.getLostCrewMembers().get();
    }

    /**
     * this visit method extract the attributes printed on the card.
     *
     * @param card SmugglersCard processed
     */
    public void visit(SmugglersCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.trialRunCard = card.isTrialRunCard();
        this.requiredCannonStrength = card.getRequiredCannonStrength().get();
        this.lostGoods = card.getLostGoods().get();
        this.goodsList = card.getGoodsList();
        this.lostDays = card.getLostDays().get();
    }

    /**
     * this visit method extract the attributes printed on the card.
     *
     * @param card StarDust card processed
     */
    public void visit(StardustCard card) {
        this.name = card.getName();
        this.level = card.getLevel();
        this.uniqueID = card.getUniqueID();
        this.trialRunCard = card.isTrialRunCard();
    }

    public void visit(SabotageCard card) {

    }

/*================================GETTERS AREA==================================*/
    /**
     * Gets the name of the card visited.
     *
     * @return the name of the card.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the level of the card visited.
     *
     * @return the card level.
     */
    public CardLevel getLevel() {
        return level;
    }

    /**
     * Checks if the visited card is a trial run card.
     *
     * @return {@code true} if the card is a trial run card, {@code false} otherwise.
     */
    public boolean isTrialRunCard() {
        return trialRunCard;
    }

    //altri visit

    //-------------

    /**
     * Gets the unique identifier of the card visited.
     *
     * @return the unique ID of the card.
     */
    public String getUniqueID() {
        return uniqueID;
    }

    /**
     * Gets the number of days lost as an effect of the card.
     *
     * @return the number of lost days.
     */
    public int getLostDays() {
        return lostDays;
    }

    /**
     * Gets the list of planets associated with the card (PlanetCard).
     *
     * @return an ArrayList of Planet objects, or null if not applicable.
     */
    public ArrayList<Planet> getPlanetList() {
        return planetList;
    }

    /**
     * Gets the list of criteria associated with the card (CombatZoneCard).
     *
     * @return an ArrayList of Criterion objects, or null if not applicable.
     */
    public ArrayList<Criterion> getCriterionList() {
        return criterionList;
    }

    /**
     * Gets the list of penalties associated with the card (CombatZoneCard).
     * This is the entity representation.
     *
     * @return an ArrayList of Penalty objects, or null if not applicable.
     */
    public ArrayList<Penalty> getPenaltyList() {
        return penaltyList;
    }

    /**
     * Gets the list of meteors associated with the card (MeteorCard).
     *
     * @return an ArrayList of Meteor objects, or null if not applicable.
     */
    public ArrayList<Meteor> getMeteorList() {
        return meteorList;
    }

    /**
     * Gets the number of crew members lost as an effect of the card.
     *
     * @return the number of lost crew members.
     */
    public int getLostCrewMembers() {
        return lostCrewMembers;
    }

    /**
     * Gets the number of credits gained as an effect of the card.
     *
     * @return the number of gained credits.
     */
    public int getGainedCredits() {
        return gainedCredits;
    }

    /**
     * Gets the list of goods associated with the card.
     *
     * @return an ArrayList of Goods objects, or null if not applicable.
     */
    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }

    /**
     * Gets the number of required crew members for an action on the card.
     *
     * @return the number of required crew members.
     */
    public int getRequiredCrewMembers() {
        return requiredCrewMembers;
    }

    /**
     * Gets the required cannon strength for an action on the card.
     *
     * @return the required cannon strength.
     */
    public int getRequiredCannonStrength() {
        return requiredCannonStrength;
    }

    /**
     * Gets the number of goods lost as an effect of the card.
     *
     * @return the number of lost goods.
     */
    public int getLostGoods() {
        return lostGoods;
    }

    /**
     * Gets the list of cannon fire shots associated with the card .
     *
     * @return an ArrayList of CannonFire objects, or null if not applicable.
     */
    public ArrayList<CannonFire> getShotsList() {
        return shotsList;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public AttributeExtractorVisitor clone() {
        try {
            toDTO();

            AttributeExtractorVisitor clone = (AttributeExtractorVisitor) super.clone();
            clone.name = this.name;
            clone.level = this.level;
            clone.trialRunCard = this.trialRunCard;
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

}
