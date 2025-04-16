package it.polimi.ingsw.model.card;

import it.polimi.ingsw.visitor.CardVisitor;

/**
 * @author Alessandro Palliccia
 */
public class SabotageCard extends Card {

    public SabotageCard() {}

    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

}
