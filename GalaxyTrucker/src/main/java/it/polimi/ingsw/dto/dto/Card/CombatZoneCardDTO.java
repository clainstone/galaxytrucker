package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.CombatZoneCard;
import it.polimi.ingsw.model.Card.Criterion;

import java.io.Serializable;

/**
 * Data Transfer Object for CombatZoneCard.
 */
public class CombatZoneCardDTO extends CardDTO implements Serializable, Cloneable {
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

    public Card toEntity(){
        CombatZoneCard card = new CombatZoneCard();
        super.toEntity(card);
        card.setFirstCriterion(this.getFirstCriterion());
        card.setSecondCriterion(this.getSecondCriterion());
        card.setThirdCriterion(this.getThirdCriterion());
        card.setFirstPenalty(this.getFirstPenalty().toEntity());
        card.setSecondPenalty(this.getSecondPenalty().toEntity());
        card.setThirdPenalty(this.getThirdPenalty().toEntity());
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