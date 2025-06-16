package it.polimi.ingsw.dto.dto.Card;

import com.fasterxml.jackson.annotation.JsonIgnore;
import it.polimi.ingsw.model.Card.AbandonedShipCard;
import it.polimi.ingsw.model.Card.Card;

import java.io.Serial;
import java.io.Serializable;

public class AbandonedShipCardDTO extends AttributeCardsDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    public AbandonedShipCardDTO() {
    }

    public Card getEntity(){
        AbandonedShipCard card = new AbandonedShipCard();
        super.populateEntity(card);
        return card;
    }

    public AbandonedShipCardDTO clone() {
        return (AbandonedShipCardDTO) super.clone();
    }
}
