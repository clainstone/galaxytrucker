package it.polimi.ingsw.model.Card;


import it.polimi.ingsw.visitor.CardVisitor;

/**Represents the slavers Card
 * @author Alessandro Palliccia
 */
public class SlaversCard extends AttributeCards {
    /**
     * Default constructor
     */
    public SlaversCard() {}

    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

}
