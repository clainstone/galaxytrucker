package it.polimi.ingsw.model.card;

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
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
