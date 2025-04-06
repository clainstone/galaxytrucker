package it.polimi.ingsw.model.card;

import it.polimi.ingsw.controller.Visitor;

/**
 * @author Alessandro Palliccia
 */
public class EpidemicCard extends Card {
    /*public EpidemicCard(String id, String name, CardLevel level, boolean trial) {
        super(id, name,level,trial);
    }*/

    @Override
    public void accept(Visitor visitor){
        visitor.visit(this);
    }
}
