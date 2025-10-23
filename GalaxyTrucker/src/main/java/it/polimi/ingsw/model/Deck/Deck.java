package it.polimi.ingsw.model.Deck;

import it.polimi.ingsw.model.Card.Card;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Describes a generic deck of cardsLevelTwo
 *
 * @author alessandro
 */
public class Deck implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final int MIXTIMES = 2;
    ArrayList<Card> cards;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Default constructor
     */
    public Deck() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Method used to mix the Deck
     */
    public void mix() {
        for (int i = 0; i < MIXTIMES; i++) {
            Collections.shuffle(cards);
        }
    }

    /**
     * Removes the first card from the deck. This method modifies the current state of the deck
     * by eliminating the card at the first position in the list of cardsLevelTwo.
     */
    public void removeFirstCard() {
        cards.removeFirst();
    }

/*================================GETTERS AREA==================================*/
    /**
     * Getter of the first Card
     *
     * @return the first Card
     */
    public Card getFirstCard() {
        return cards.getFirst();
    }

    /**
     * Getters of cardsLevelTwo list
     *
     * @return a copy of cardsLevelTwo list
     */
    public ArrayList<Card> getCards() {
        return new ArrayList<>(cards);
    }

    /**
     * Checks if the deck is empty by verifying if the internal list of cardsLevelTwo has no elements.
     * This method determines if the deck contains any cardsLevelTwo or not.
     *
     * @return true if the deck has no cardsLevelTwo, false otherwise
     */
    public boolean isEmpty() {
        return cards.isEmpty();
    }

//*================================SETTERS AREA==================================*/
    public void setCards(ArrayList<Card> cards) {
        this.cards = cards;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public Deck clone() {
        try {
            Deck clone = (Deck) super.clone();
            if (this.cards != null) {
                clone.cards = new ArrayList<>(this.cards);
            } else {
                clone.cards = null;
            }
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Cloning of Deck failed", e);
        }
    }


}
