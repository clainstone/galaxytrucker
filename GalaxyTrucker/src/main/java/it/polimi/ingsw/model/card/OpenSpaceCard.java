package it.polimi.ingsw.model.card;

import it.polimi.ingsw.visitor.CardVisitor;

/**
 * @author Alessandro Palliccia
 */
public class OpenSpaceCard extends Card {
    /*public OpenSpaceCard(String id, String name,CardLevel level, boolean trial) {
        super(id,name,level,trial);
    }*/

    @Override
    public void accept(CardVisitor cardVisitor){
        cardVisitor.visit(this);
    }
}
