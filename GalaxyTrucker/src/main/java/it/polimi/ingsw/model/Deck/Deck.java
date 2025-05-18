package it.polimi.ingsw.model.Deck;

import it.polimi.ingsw.exceptions.EmptyDeckException;
import it.polimi.ingsw.model.Card.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.*;

/** Describes a generic deck of cards
 * @author alessandro
 */
public class Deck implements Serializable {
    ArrayList<Card> cards;
    private final int MIXTIMES = 2;

    /**
     * Default constructor
     */
    public Deck() {}


    /**
     * Method used to mix the Deck
     */
    public void mix()  {
        for(int i=0; i<MIXTIMES; i++){
            Collections.shuffle(cards);
        }
    }

    /**
     * Getter of the first Card
     * @return the first Card
     */
    public Card getFirstCard(){
        return cards.getFirst();
    }

    /**
     * Removes the first card from the deck. This method modifies the current state of the deck
     * by eliminating the card at the first position in the list of cards.
     */
    public void removeFirstCard(){
        cards.removeFirst();
    }

    /**
     * Getters of cards list
     * @return a copy of cards list
     */
    public ArrayList<Card> getCards(){
        return new ArrayList<>(cards);
    }

    /**
     * Checks if the deck is empty by verifying if the internal list of cards has no elements.
     * This method determines if the deck contains any cards or not.
     * @return true if the deck has no cards, false otherwise
     */
    public boolean isEmpty(){
        return cards.isEmpty();
    }

    public void setCards(ArrayList<Card> cards) {
        this.cards = cards;
    }


}
