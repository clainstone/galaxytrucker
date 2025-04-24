package it.polimi.ingsw.model.Deck;

import it.polimi.ingsw.exceptions.EmptyDeckException;
import it.polimi.ingsw.model.Card.*;
import java.util.ArrayList;
import java.util.*;

/** Describes a generic deck of cards
 * @author alessandro
 */
public abstract class Deck {
    ArrayList<Card> cards;
    int numOfCards;

    /**
     * Default constructor
     */
    public Deck() {}
    /**
     * Getter of the number of cards
     * @return the number of cards
     */
    public int getNumOfCards(){
        return numOfCards;
    }

    /**
     * Method used to mix the Deck
     */
    public void mix() throws EmptyDeckException {
        if(cards.isEmpty()){
            throw new EmptyDeckException("Deck is empty");
        }
        for(int i=0; i<10; i++){
            Collections.shuffle(cards);
        }
    }

    /**
     * Getter of the first card
     * @return the first card
     */
    public Card getFirstCard(){
        return cards.getFirst();
    }

    /**
     * Draw a random card from the deck
     * @return a random card
     */
    public Card drawACard() throws EmptyDeckException {
        if(cards.isEmpty()){
            throw new EmptyDeckException("Deck is empty");
        }
        return cards.removeFirst();

    }

    /**
     * Getters of cards list
     * @return a copy of cards list
     */
    public ArrayList<Card> getCards(){
        return new ArrayList<>(cards);
    }



}
