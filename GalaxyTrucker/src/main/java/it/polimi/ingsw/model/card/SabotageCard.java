package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.Visitor;

/**
 * @author Alessandro Palliccia
 */
public class SabotageCard extends Card {

    public SabotageCard() {}

    @Override
    public void accept(Visitor visitor){
        visitor.visit(this);
    }
}
