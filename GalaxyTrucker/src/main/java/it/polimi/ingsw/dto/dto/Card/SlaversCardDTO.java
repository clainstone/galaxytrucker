package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.SlaversCard;

import java.io.Serial;
import java.io.Serializable;

public class SlaversCardDTO extends AttributeCardsDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;

/*================================CONSTRUCTORS AREA==================================*/
    public SlaversCardDTO() {
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * Creates a SlaversCard instance from this DTO.
     *
     * @return a new SlaversCard
     */
    public Card getEntity() {
        SlaversCard card = new SlaversCard();
        super.populateEntity(card);
        return card;
    }

    public SlaversCardDTO clone() {
        return (SlaversCardDTO) super.clone();
    }
}
