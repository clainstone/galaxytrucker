package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.AttributeCards;
import it.polimi.ingsw.model.Card.Card;

import java.io.Serial;
import java.io.Serializable;

/**
 * Data Transfer Object for AttributeCards.
 * Contains the basic attributes as plain values for serialization and transfer.
 */
public abstract class AttributeCardsDTO extends CardDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Integer lostDays;
    private Integer gainedCredits;
    private Integer lostCrewMembers;
    private Integer requiredCannonStrength;
    private Integer requiredCrewMembers;
    private Integer lostGoods;


/*================================CONSTRUCTORS AREA==================================*/
    public AttributeCardsDTO() {
    }


/*================================GETTERS AREA==================================*/
    public Integer getLostDays() {
        return lostDays;
    }

    public Integer getGainedCredits() {
        return gainedCredits;
    }

    public Integer getLostCrewMembers() {
        return lostCrewMembers;
    }

    public Integer getRequiredCannonStrength() {
        return requiredCannonStrength;
    }

    public Integer getRequiredCrewMembers() {
        return requiredCrewMembers;
    }

    public Integer getLostGoods() {
        return lostGoods;
    }

//*================================SETTERS AREA==================================*/
    public void setLostDays(Integer lostDays) {
        this.lostDays = lostDays;
    }

    public void setGainedCredits(Integer gainedCredits) {
        this.gainedCredits = gainedCredits;
    }

    public void setLostCrewMembers(Integer lostCrewMembers) {
        this.lostCrewMembers = lostCrewMembers;
    }

    public void setRequiredCannonStrength(Integer requiredCannonStrength) {
        this.requiredCannonStrength = requiredCannonStrength;
    }

    public void setRequiredCrewMembers(Integer requiredCrewMembers) {
        this.requiredCrewMembers = requiredCrewMembers;
    }

    public void setLostGoods(Integer lostGoods) {
        this.lostGoods = lostGoods;
    }

/*================================NOT PUBBLIC METHODS AREA==================================*/
    protected void populateEntity(AttributeCards attributeCards) {
        super.populateEntity(attributeCards);
        attributeCards.setLostDays(this.getLostDays());
        attributeCards.setGainedCredits(this.getGainedCredits());
        attributeCards.setLostCrewMembers(this.getLostCrewMembers());
        attributeCards.setRequiredCannonStrength(this.getRequiredCannonStrength());
        attributeCards.setRequiredCrewMembers(this.getRequiredCrewMembers());
        attributeCards.setLostGoods(this.getLostGoods());
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    public abstract Card getEntity();

    @Override
    public AttributeCardsDTO clone() {
        AttributeCardsDTO clone = (AttributeCardsDTO) super.clone();
        clone.lostDays = this.lostDays;
        clone.gainedCredits = this.gainedCredits;
        clone.lostCrewMembers = this.lostCrewMembers;
        clone.requiredCannonStrength = this.requiredCannonStrength;
        clone.requiredCrewMembers = this.requiredCrewMembers;
        clone.lostGoods = this.lostGoods;
        return clone;
    }


}