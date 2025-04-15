package it.polimi.ingsw.model.card;


import it.polimi.ingsw.model.Visitor;
import it.polimi.ingsw.model.others.Goods;

import java.util.List;
import java.util.Optional;

/**Represents the slavers Card
 * @author Alessandro Palliccia
 */
public class SlaversCard extends AttributeCards {
    /**
     * Default constructor
     */
    public SlaversCard() {}

    @Override
    public void accept(Visitor visitor){
        visitor.visit(this);
    }
}
