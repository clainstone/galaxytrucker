package it.polimi.ingsw.model.card;



import it.polimi.ingsw.visitor.CardVisitor;

import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class MeteorCard extends Card {
    private int numOfMeteors;
    private ArrayList<Meteor> meteorsList;

    /*public MeteorCard(String id, String name,CardLevel level, boolean trial, ArrayList<Meteor> meteorsList) {
        super(id, name, level, trial);
        meteorsList = new ArrayList<Meteor>(meteorsList);
        this.numOfMeteors = meteorsList.size();
    }*/

    public ArrayList<Meteor> getMeteorsList() {
        return meteorsList;
    }
    public void setMeteorsList(ArrayList<Meteor> meteorsList) {
        this.meteorsList = meteorsList;
    }
    public int getNumOfMeteors() {
        return numOfMeteors;
    }

    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

}
