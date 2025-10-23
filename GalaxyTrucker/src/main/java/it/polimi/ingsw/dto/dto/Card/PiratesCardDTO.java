package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.CannonFire;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.PiratesCard;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

public class PiratesCardDTO extends AttributeCardsDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private ArrayList<CannonFire> shotsList;

/*================================CONSTRUCTORS AREA==================================*/
    public PiratesCardDTO() {
    }

/*================================GETTERS AREA==================================*/
    public ArrayList<CannonFire> getShotsList() {
        return shotsList;
    }

    public int getNumOfShots() {
        return shotsList != null ? shotsList.size() : 0;
    }

//*================================SETTERS AREA==================================*/
    public void setShotsList(ArrayList<CannonFire> shotsList) {
        this.shotsList = shotsList;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * Creates a PiratesCard instance from this DTO.
     * Populates and sets the shots list for pirate attacks.
     *
     * @return a new PiratesCard with shot configurations
     */
    @Override
    public Card getEntity() {
        PiratesCard card = new PiratesCard();
        super.populateEntity(card);
        card.setShotsList(this.shotsList);
        return card;
    }

    public PiratesCardDTO clone() {
        PiratesCardDTO card = (PiratesCardDTO) super.clone();
        card.shotsList = new ArrayList<>(this.shotsList);
        return card;
    }


}