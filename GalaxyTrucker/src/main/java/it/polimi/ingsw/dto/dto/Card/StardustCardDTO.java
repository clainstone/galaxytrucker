package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.StardustCard;

import java.io.Serial;
import java.io.Serializable;

public class StardustCardDTO extends CardDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;

/*================================CONSTRUCTORS AREA==================================*/
    public StardustCardDTO() {
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * creates a new instance of the StardustCard, populates it with his prefixed datas.
     *
     * @return the new StardustCard's instance created
     */
    @Override
    public Card getEntity() {
        StardustCard card = new StardustCard();
        super.populateEntity(card);
        return card;
    }

    public StardustCardDTO clone() {
        return (StardustCardDTO) super.clone();
    }

}
