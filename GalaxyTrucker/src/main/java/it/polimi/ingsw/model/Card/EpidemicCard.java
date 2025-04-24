package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.visitor.CardVisitor;

/**
 * @author Alessandro Palliccia
 */
public class EpidemicCard extends Card {

    public EpidemicCard() {}

    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }


    @Override
    public void accept(AttributeExtractorVisitor attributeExtractorVisitor){
        attributeExtractorVisitor.visit(this);
    }
}
