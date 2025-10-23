package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.Meteor;
import it.polimi.ingsw.model.Card.MeteorCard;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

public class MeteorCardDTO extends CardDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private ArrayList<Meteor> meteorsList;

/*================================CONSTRUCTORS AREA==================================*/
    public MeteorCardDTO() {
    }

/*================================GETTERS AREA==================================*/
    public ArrayList<Meteor> getMeteorsList() {
        return meteorsList;
    }

//*================================SETTERS AREA==================================*/
    public void setMeteorsList(ArrayList<Meteor> meteorsList) {
        this.meteorsList = meteorsList;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * Creates a MeteorCard instance from this DTO.
     * Populates and sets the meteors list.
     *
     * @return a new MeteorCard
     */
    public Card getEntity() {
        MeteorCard card = new MeteorCard();
        super.populateEntity(card);
        card.setMeteorsList(this.meteorsList);
        return card;
    }

    public MeteorCardDTO clone() {
        MeteorCardDTO card = (MeteorCardDTO) super.clone();
        card.meteorsList = new ArrayList<>(this.meteorsList);
        return card;
    }
}
