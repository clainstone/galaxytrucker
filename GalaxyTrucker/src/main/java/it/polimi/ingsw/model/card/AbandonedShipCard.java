package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.Visitor;

import java.util.Optional;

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
