package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.EpidemicCard;

import java.io.Serial;
import java.io.Serializable;

public class EpidemicCardDTO extends CardDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;

/*================================CONSTRUCTORS AREA==================================*/
    public EpidemicCardDTO() {
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * Creates an EpidemicCard instance from this DTO.
     *
     * @return a new EpidemicCard with standard card properties
     */
    public Card getEntity() {
        EpidemicCard card = new EpidemicCard();
        super.populateEntity(card);
        return card;
    }

    public EpidemicCardDTO clone() {
        return (EpidemicCardDTO) super.clone();
    }


}
