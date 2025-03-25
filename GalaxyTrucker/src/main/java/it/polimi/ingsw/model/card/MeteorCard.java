package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.command.Command;

import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class MeteorCard extends Card {
    private int numOfMeteors;
    private ArrayList<Meteor> meteorsList;

    public MeteorCard(CardLevel level, boolean trial, Command command, String name, ArrayList<Meteor> meteorsList) {
        super(level, trial, command, name);
        meteorsList = new ArrayList<Meteor>(meteorsList);
        this.numOfMeteors = meteorsList.size();
    }

    public ArrayList<Meteor> getMeteorsList() {
        return meteorsList;
    }
    public int getNumOfMeteors() {
        return numOfMeteors;
    }
}
