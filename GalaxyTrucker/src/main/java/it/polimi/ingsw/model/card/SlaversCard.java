package it.polimi.ingsw.model.card;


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
