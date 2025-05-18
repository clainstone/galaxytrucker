package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.SabotageCard;

import java.io.Serializable;

public class SabotageCardDTO extends CardDTO implements Serializable {
    public SabotageCardDTO() {}

    public Card toEntity(){
        SabotageCard  sabotageCard = new SabotageCard();
        super.toEntity(sabotageCard);
        return sabotageCard;
    }
}