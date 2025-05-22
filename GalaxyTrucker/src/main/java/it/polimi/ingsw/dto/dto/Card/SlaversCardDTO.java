package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.SlaversCard;

import java.io.Serializable;

public class SlaversCardDTO extends AttributeCardsDTO implements Serializable, Cloneable {
    public SlaversCardDTO() {
    }

    public Card getEntity(){
        SlaversCard card = new SlaversCard();
        super.populateEntity(card);
        return card;
    }

    public SlaversCardDTO clone()  {
        return (SlaversCardDTO) super.clone();
    }
}
