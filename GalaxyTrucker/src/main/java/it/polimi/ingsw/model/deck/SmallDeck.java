package it.polimi.ingsw.model.deck;


import java.util.ArrayList;
import it.polimi.ingsw.model.card.*;

/**Represents the deck used in building phase of the game, later it's used as game deck during the flying phase.
 * In building phase, if the game is not trial, there are exactly 4 instances of this class that converges in only
 * one instance when the last timer ends. If the game is trial exists only one instance of this class.
 * @author Alessandro Palliccia
 */
public class SmallDeck extends Deck {
    /**
     * SmallDeck constructor
     * @param cards
     */
    public SmallDeck(ArrayList<Card> cards) {
        this.cards = new ArrayList<>(cards);
    }

    /**
     * Merges two deck into one
     * @param deck
     * @return the merged SmallDeck
     */
    public SmallDeck mergeWithDeck(SmallDeck deck){
        cards.addAll(deck.getDeck());
        return new SmallDeck(cards);
    }

    /**
     * Getter of deck
     * @return the current deck
     */
    private ArrayList<Card> getDeck(){
        return cards;
    }
}
