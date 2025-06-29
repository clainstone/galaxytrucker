package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.AttributeCardsDTO;
import it.polimi.ingsw.dto.dto.Card.CardDTO;

import java.util.*;

/**
 * Abstraction that describes cardsLevelTwo that have attributes in common
 *
 * @author Alessandro Palliccia
 */

public abstract class AttributeCards extends Card {

    private Optional<Integer> lostDays;
    private Optional<Integer> gainedCredits;
    private Optional<Integer> lostCrewMembers;
    private Optional<Integer> requiredCannonStrength;
    private Optional<Integer> requiredCrewMembers;
    private Optional<Integer> lostGoods;

    /**
     * empty class constructor
     */
    public AttributeCards() {
    }

    /**
     * setter lost days.
     * @param lostDays lost days to be set
     */
    public void setLostDays(Integer lostDays) {
        this.lostDays = Optional.ofNullable(lostDays);
    }

    /**
     * getter lost days.
     * @return lostDays
     */
    public Optional<Integer> getLostDays() {
        return lostDays;
    }

    /**
     * setter Gained Credits.
     * @param gainedCredits credits to be gained
     */
    public void setGainedCredits(Integer gainedCredits) {
        this.gainedCredits = Optional.ofNullable(gainedCredits);
    }

    /**
     * getter gained Credits.
     * @return credits gained
     */
    public Optional<Integer> getGainedCredits() {
        return gainedCredits;
    }

    /**
     * setter lost CrewMembers.
     * @param lostCrewMembers
     */
    public void setLostCrewMembers(Integer lostCrewMembers) {
        this.lostCrewMembers = Optional.ofNullable(lostCrewMembers);
    }

    /**
     * getter lost CrewMembers.
     * @return lostCrewMembers
     */
    public Optional<Integer> getLostCrewMembers() {
        return lostCrewMembers;
    }

    /**
     * setter RequireCannonStrength.
     * @param requiredCannonStrength cannon strength to be set
     */
    public void setRequiredCannonStrength(Integer requiredCannonStrength) {
        this.requiredCannonStrength = Optional.ofNullable(requiredCannonStrength);
    }

    /**
     * gettere of requiredCannonStrenght.
     * @return requireCannonStrength
     */
    public Optional<Integer> getRequiredCannonStrength() {
        return requiredCannonStrength;
    }

    /**
     * setter RequiredCrewMembers.
     * @param requiredCrewMembers CrewMembers to be set
     */
    public void setRequiredCrewMembers(Integer requiredCrewMembers) {
        this.requiredCrewMembers = Optional.ofNullable(requiredCrewMembers);
    }

    /**
     * getter requireCrewMembers.
     * @return requiredCrewMembers
     */
    public Optional<Integer> getRequiredCrewMembers() {
        return requiredCrewMembers;
    }

    /**
     * setter LostGoods.
     * @param lostGoods lostGoods to be set
     */
    public void setLostGoods(Integer lostGoods) {
        this.lostGoods = Optional.ofNullable(lostGoods);
    }

    /**
     * getter lost Goods.
     * @return lostGoods
     */
    public Optional<Integer> getLostGoods() {
        return lostGoods;
    }

    /**
     * This method is used for testing purposes
     *
     * @return String converted value of this
     */
    @Override
    public String toString() {
        return "Card{" + "id='" + getUniqueID() + '\'' + ", name='" + getName() + '\'' + ", level='" + getLevel() + '\'' + ", trial=" + isTrialRunCard() + ", lostDays=" + lostDays + ", gainedCredits=" + gainedCredits + ", lostCrewMembers=" + lostCrewMembers + ", requiredCannonStrength=" + requiredCannonStrength + ", requireCrewMembers=" + requiredCrewMembers + ", lostGoods=" + lostGoods + '}';
    }

    /**
     * accept method for visitor pattern for CardVisitor.
     * @param visitor
     */
    abstract public void accept(CardVisitor visitor);

    /**
     * accept method for visitor patter for AttributeExtractorVisitor.
     * @param attributeExtractorVisitor
     */
    public abstract void accept(AttributeExtractorVisitor attributeExtractorVisitor);

    /**
     * Populates the given {@link AttributeCardsDTO} instance with the values from this {@code AttributeCards}.
     * This includes both the base card fields and the specific attribute fields.
     *
     * @param cardDTO the {@code AttributeCardsDTO} instance to populate
     */
    public void populateDTO(AttributeCardsDTO cardDTO) {
        super.populateDTO(cardDTO);
        if (lostDays != null) cardDTO.setLostDays(lostDays.orElse(null));
        if (gainedCredits != null) cardDTO.setGainedCredits(gainedCredits.orElse(null));
        if (lostCrewMembers != null) cardDTO.setLostCrewMembers(lostCrewMembers.orElse(null));
        if (requiredCannonStrength != null) cardDTO.setRequiredCannonStrength(requiredCannonStrength.orElse(null));
        if (requiredCrewMembers != null) cardDTO.setRequiredCrewMembers(requiredCrewMembers.orElse(null));
        if (lostGoods != null) cardDTO.setLostGoods(lostGoods.orElse(null));
    }

    public abstract CardDTO getDTO();

}
