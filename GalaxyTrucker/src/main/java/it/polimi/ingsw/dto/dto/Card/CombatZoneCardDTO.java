package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.CombatZoneCard;
import it.polimi.ingsw.model.Card.Criterion;

import java.io.Serial;
import java.io.Serializable;

/**
 * Data Transfer Object for CombatZoneCard.
 */
public class CombatZoneCardDTO extends CardDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Criterion firstCriterion;
    private Criterion secondCriterion;
    private Criterion thirdCriterion;
    private PenaltyDTO firstPenalty;
    private PenaltyDTO secondPenalty;
    private PenaltyDTO thirdPenalty;

    public CombatZoneCardDTO() {}

    public Criterion getFirstCriterion() {
        return firstCriterion;
    }

    public void setFirstCriterion(Criterion firstCriterion) {
        this.firstCriterion = firstCriterion;
    }

    public Criterion getSecondCriterion() {
        return secondCriterion;
    }

    public void setSecondCriterion(Criterion secondCriterion) {
        this.secondCriterion = secondCriterion;
    }

    public Criterion getThirdCriterion() {
        return thirdCriterion;
    }

    public void setThirdCriterion(Criterion thirdCriterion) {
        this.thirdCriterion = thirdCriterion;
    }

    public PenaltyDTO getFirstPenalty() {
        return firstPenalty;
    }

    public void setFirstPenalty(PenaltyDTO firstPenalty) {
        this.firstPenalty = firstPenalty;
    }

    public PenaltyDTO getSecondPenalty() {
        return secondPenalty;
    }

    public void setSecondPenalty(PenaltyDTO secondPenalty) {
        this.secondPenalty = secondPenalty;
    }

    public PenaltyDTO getThirdPenalty() {
        return thirdPenalty;
    }

    public void setThirdPenalty(PenaltyDTO thirdPenalty) {
        this.thirdPenalty = thirdPenalty;
    }
    /**
     * Creates a CombatZoneCard instance from this DTO.
     * Populates base card properties and sets combat criteria with their associated penalties.
     *
     * @return a new CombatZoneCard with criteria and penalty configurations
     */
    public Card getEntity(){
        CombatZoneCard card = new CombatZoneCard();
        super.populateEntity(card);
        card.setFirstCriterion(this.getFirstCriterion());
        card.setSecondCriterion(this.getSecondCriterion());
        card.setThirdCriterion(this.getThirdCriterion());
        card.setFirstPenalty(this.getFirstPenalty().getEntity());
        card.setSecondPenalty(this.getSecondPenalty().getEntity());
        card.setThirdPenalty(this.getThirdPenalty().getEntity());
        return card;
    }

    public CombatZoneCardDTO clone()  {
        CombatZoneCardDTO card = (CombatZoneCardDTO) super.clone();
        card.firstCriterion = this.firstCriterion;
        card.secondCriterion = this.secondCriterion;
        card.thirdCriterion = this.thirdCriterion;
        card.firstPenalty = this.firstPenalty.clone();
        card.secondPenalty = this.secondPenalty.clone();
        card.thirdPenalty = this.thirdPenalty.clone();
        return card;
    }
}