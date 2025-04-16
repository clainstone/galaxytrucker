package it.polimi.ingsw.model.card;

import it.polimi.ingsw.visitor.CardVisitor;

/**
 * @author Alessandro Palliccia
 */
public class AbandonedShipCard extends AttributeCards {
    /**
     * Default constructor
     */
    public AbandonedShipCard() {
    }

    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }
}
