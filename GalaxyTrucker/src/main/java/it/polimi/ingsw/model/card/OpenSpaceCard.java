package it.polimi.ingsw.model.card;

/**
 * @author Alessandro Palliccia
 */
public class OpenSpaceCard extends Card {

    public OpenSpaceCard() {}

    @Override
    public void accept(Visitor visitor){
        visitor.visit(this);
    }
}
