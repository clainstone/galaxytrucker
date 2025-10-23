package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.AbandonedShipCard;
import it.polimi.ingsw.model.Card.Card;

import java.io.Serial;
import java.io.Serializable;

/**
 * abandonedShipCard's DTO
 */
public class AbandonedShipCardDTO extends AttributeCardsDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;

/*================================CONSTRUCTORS AREA==================================*/
    public AbandonedShipCardDTO() {
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * getter of the abandoned ship
     * creates a new instance of the card and populates it
     *
     * @return card
     */
    public Card getEntity() {
        AbandonedShipCard card = new AbandonedShipCard();
        super.populateEntity(card);
        return card;
    }

    public AbandonedShipCardDTO clone() {
        return (AbandonedShipCardDTO) super.clone();
    }
}
