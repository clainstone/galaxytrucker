package it.polimi.ingsw.model.deck;


import java.util.ArrayList;
import it.polimi.ingsw.model.card.*;

/**Represents the deck used in building phase of the game, later it's used as gameDeck during the flying phase.
 * @author Alessandro Palliccia
 */
public class SmallDeck extends Deck {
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
