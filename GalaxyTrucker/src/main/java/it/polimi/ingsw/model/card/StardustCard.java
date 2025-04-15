package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.Visitor;

/**
 * @author Alessandro Palliccia
 */
public class StardustCard extends Card {

    public StardustCard() {}

    @Override
    public void accept(Visitor visitor){
        visitor.visit(this);
    }
}
