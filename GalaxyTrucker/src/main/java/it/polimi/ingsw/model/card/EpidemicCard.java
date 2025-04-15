package it.polimi.ingsw.model.card;

/**
 * @author Alessandro Palliccia
 */
public class EpidemicCard extends Card {

    public EpidemicCard() {}

    @Override
    public void accept(Visitor visitor){
        visitor.visit(this);
    }
}
