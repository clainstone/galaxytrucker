package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.OpenSpaceCard;

import java.io.Serializable;

public class OpenSpaceCardDTO extends CardDTO implements Serializable, Cloneable {
    public OpenSpaceCardDTO() {
    }

    @Override
    public Card getEntity() {
        OpenSpaceCard card = new OpenSpaceCard();
        super.populateEntity(card);
        return card;
    }

    public OpenSpaceCardDTO clone()  {
        return (OpenSpaceCardDTO) super.clone();
    }

}
