package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.EpidemicCard;

import java.io.Serializable;

public class EpidemicCardDTO extends CardDTO implements Serializable, Cloneable {
    public EpidemicCardDTO() {
    }

    public Card getEntity(){
        EpidemicCard card = new EpidemicCard();
        super.populateEntity(card);
        return card;
    }

    public EpidemicCardDTO clone(){
        return (EpidemicCardDTO) super.clone();
    }


}
