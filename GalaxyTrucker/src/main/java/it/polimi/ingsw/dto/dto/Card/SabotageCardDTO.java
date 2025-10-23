package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.SabotageCard;

import java.io.Serial;
import java.io.Serializable;

public class SabotageCardDTO extends CardDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;

/*================================CONSTRUCTORS AREA==================================*/
    public SabotageCardDTO() {
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * Creates a new SabotageCardDTO instance and populates it.
     *
     * @return the new sabotageCard
     */
    public Card getEntity() {
        SabotageCard sabotageCard = new SabotageCard();
        super.populateEntity(sabotageCard);
        return sabotageCard;
    }

    public SabotageCardDTO clone() {
        return (SabotageCardDTO) super.clone();
    }
}