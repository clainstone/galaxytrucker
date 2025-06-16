package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.StardustCard;

import java.io.Serial;
import java.io.Serializable;

public class StardustCardDTO extends CardDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    public StardustCardDTO() {
    }

    @Override
    public Card getEntity() {
       StardustCard card = new StardustCard();
       super.populateEntity(card);
       return card;
    }

    public StardustCardDTO clone()  {
        return (StardustCardDTO) super.clone();
    }

}
