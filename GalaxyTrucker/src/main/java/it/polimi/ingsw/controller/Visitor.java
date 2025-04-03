package it.polimi.ingsw.controller;
import it.polimi.ingsw.model.card.Card;

public interface Visitor {
    public void visit(Card card);
}
