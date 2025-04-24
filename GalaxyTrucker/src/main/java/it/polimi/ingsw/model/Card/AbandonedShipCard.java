package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.visitor.AttributeExtractorVisitor;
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

    @Override
    public void accept(AttributeExtractorVisitor attributeExtractorVisitor){
        attributeExtractorVisitor.visit(this);
    }


}
