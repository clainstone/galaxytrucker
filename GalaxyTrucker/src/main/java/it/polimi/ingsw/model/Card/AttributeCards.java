package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.AttributeCardsDTO;
import it.polimi.ingsw.dto.dto.Card.CardDTO;

import java.util.Optional;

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

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * empty class constructor
     */
    public AttributeCards() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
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

/*================================GETTERS AREA==================================*/
    public Optional<Integer> getLostDays() {
        return lostDays;
    }

    public Optional<Integer> getGainedCredits() {
        return gainedCredits;
    }

    public Optional<Integer> getLostCrewMembers() {
        return lostCrewMembers;
    }

    public Optional<Integer> getRequiredCannonStrength() {
        return requiredCannonStrength;
    }

    public Optional<Integer> getRequiredCrewMembers() {
        return requiredCrewMembers;
    }

    public Optional<Integer> getLostGoods() {
        return lostGoods;
    }

//*================================SETTERS AREA==================================*/
    public void setLostDays(Integer lostDays) {
        this.lostDays = Optional.ofNullable(lostDays);
    }

    public void setGainedCredits(Integer gainedCredits) {
        this.gainedCredits = Optional.ofNullable(gainedCredits);
    }

    public void setLostCrewMembers(Integer lostCrewMembers) {
        this.lostCrewMembers = Optional.ofNullable(lostCrewMembers);
    }

    public void setRequiredCannonStrength(Integer requiredCannonStrength) {
        this.requiredCannonStrength = Optional.ofNullable(requiredCannonStrength);
    }

    public void setRequiredCrewMembers(Integer requiredCrewMembers) {
        this.requiredCrewMembers = Optional.ofNullable(requiredCrewMembers);
    }

    public void setLostGoods(Integer lostGoods) {
        this.lostGoods = Optional.ofNullable(lostGoods);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public String toString() {
        return "Card{" + "id='" + getUniqueID() + '\'' + ", name='" + getName() + '\'' + ", level='" + getLevel() + '\'' + ", trial=" + isTrialRunCard() + ", lostDays=" + lostDays + ", gainedCredits=" + gainedCredits + ", lostCrewMembers=" + lostCrewMembers + ", requiredCannonStrength=" + requiredCannonStrength + ", requireCrewMembers=" + requiredCrewMembers + ", lostGoods=" + lostGoods + '}';
    }

    /**
     * accept method for visitor pattern for CardVisitor.
     *
     * @param visitor
     */
    abstract public void accept(CardVisitor visitor);

    /**
     * accept method for visitor patter for AttributeExtractorVisitor.
     *
     * @param attributeExtractorVisitor
     */
    public abstract void accept(AttributeExtractorVisitor attributeExtractorVisitor);

    public abstract CardDTO getDTO();

}
