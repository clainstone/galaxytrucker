package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.OpenSpaceCard;

import java.io.Serializable;

public class OpenSpaceCardDTO extends CardDTO implements Serializable {
    public OpenSpaceCardDTO() {
    }

    @Override
    public Card toEntity() {
        OpenSpaceCard card = new OpenSpaceCard();
        super.toEntity(card);
        return card;
    }

}
