package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.SabotageCard;

import java.io.Serializable;

public class SabotageCardDTO extends CardDTO implements Serializable, Cloneable {
    public SabotageCardDTO() {}

    public Card getEntity(){
        SabotageCard  sabotageCard = new SabotageCard();
        super.populateEntity(sabotageCard);
        return sabotageCard;
    }

    public SabotageCardDTO clone() {
        return (SabotageCardDTO) super.clone();
    }
}