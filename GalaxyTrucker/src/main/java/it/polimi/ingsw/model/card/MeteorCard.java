package it.polimi.ingsw.model.card;

import it.polimi.ingsw.visitor.CardVisitor;

import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */

public class MeteorCard extends Card {
    private ArrayList<Meteor> meteorsList;

    public MeteorCard() {}

    public void setMeteorsList(ArrayList<Meteor> meteorsList) {
        this.meteorsList = meteorsList;
    }
    public ArrayList<Meteor> getMeteorsList() {
        return meteorsList;
    }

    public int getNumOfMeteors() {
        return meteorsList.size();
    }

    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

}
