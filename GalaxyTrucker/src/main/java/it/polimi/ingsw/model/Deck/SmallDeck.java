package it.polimi.ingsw.model.Deck;

import it.polimi.ingsw.dto.dto.Deck.SmallDeckDTO;
import it.polimi.ingsw.model.Card.Card;

import java.io.Serial;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Represents the deck used in the building phase of the game; later it's used as a game deck during the flying phase.
 * In the building phase, if the game is not trial, there are exactly 4 instances of this class that converges in only
 * one instance when the last timer ends. If the game is trial exists only one instance of this class.
 *
 * @author Alessandro Palliccia
 */
public class SmallDeck extends Deck implements Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * SmallDeck constructor
     *
     * @param cards card to be used to populate the {@code SmallDeck}.
     */
    public SmallDeck(ArrayList<Card> cards) {
        this.cards = new ArrayList<>(cards);
    }

    /**
     * Default constructor
     */
    public SmallDeck() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Factory method to create an empty deck
     *
     * @return an empty instance of {@code SmallDeck} with no cards insidie it.
     */
    public static SmallDeck createEmpty() {
        return new SmallDeck(new ArrayList<>());
    }

    /**
     * Merges two decks into one. The cards from the provided deck are added to the current deck.
     *
     * @param deck the SmallDeck to merge with the current deck
     * @return a new SmallDeck instance containing all cards from both decks
     */
    public SmallDeck mergeWithDeck(SmallDeck deck) {
        cards.addAll(deck.getCards());
        return new SmallDeck(cards);
    }

    /**
     * Returns the number of cardsLevelTwo present in the deck.
     *
     * @return the current number of cardsLevelTwo in the deck
     */
    public int size() {
        return cards.size();
    }

/*================================GETTERS AREA==================================*/
    public SmallDeckDTO getDTO() {
        SmallDeckDTO dto = new SmallDeckDTO();
        if (cards != null)
            dto.setCards(cards.stream().map(Card::getDTO).collect(Collectors.toCollection(ArrayList::new)));
        return dto;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public SmallDeck clone() {
        return (SmallDeck) super.clone();
    }
}
