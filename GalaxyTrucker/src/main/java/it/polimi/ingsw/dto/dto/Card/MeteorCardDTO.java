package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.Meteor;
import it.polimi.ingsw.model.Card.MeteorCard;

import java.io.Serializable;
import java.util.ArrayList;

public class MeteorCardDTO extends CardDTO implements Serializable {
    private ArrayList<Meteor> meteorsList;

    public MeteorCardDTO() {}

    public void setMeteorsList(ArrayList<Meteor> meteorsList) {
        this.meteorsList = meteorsList;
    }

    public ArrayList<Meteor> getMeteorsList() {
        return meteorsList;
    }

    public Card toEntity(){
        MeteorCard card = new MeteorCard();
        super.toEntity(card);
        card.setMeteorsList(this.meteorsList);
        return card;
    }
}
