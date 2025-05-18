package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.AbandonedShipCard;
import it.polimi.ingsw.model.Card.Card;

import java.io.Serializable;

public class AbandonedShipCardDTO extends AttributeCardsDTO implements Serializable {

    public AbandonedShipCardDTO() {
    }

    public Card toEntity(){
        AbandonedShipCard card = new AbandonedShipCard();
        super.toEntity(card);
        return card;
    }
}
