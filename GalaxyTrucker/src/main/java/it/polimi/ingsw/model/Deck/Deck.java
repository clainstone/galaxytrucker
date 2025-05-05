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
     * Getter of the first Card
     * @return the first Card
     */
    public Card getFirstCard(){
        return cards.getFirst();
    }

    /**
     * Draw a random Card from the deck
     * @return a random Card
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

    public boolean isEmpty(){
        return cards.isEmpty();
    }


}
