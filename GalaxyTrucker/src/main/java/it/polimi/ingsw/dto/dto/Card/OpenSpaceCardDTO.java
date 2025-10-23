package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.OpenSpaceCard;

import java.io.Serial;
import java.io.Serializable;

public class OpenSpaceCardDTO extends CardDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;

/*================================CONSTRUCTORS AREA==================================*/
    public OpenSpaceCardDTO() {
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * Creates an OpenSpaceCard instance from this DTO.
     *
     * @return a new OpenSpaceCard
     */
    @Override
    public Card getEntity() {
        OpenSpaceCard card = new OpenSpaceCard();
        super.populateEntity(card);
        return card;
    }

    public OpenSpaceCardDTO clone() {
        return (OpenSpaceCardDTO) super.clone();
    }

}
