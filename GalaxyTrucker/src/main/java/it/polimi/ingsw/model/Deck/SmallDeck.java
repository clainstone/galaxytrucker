package it.polimi.ingsw.model.Deck;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.stream.Collectors;

import it.polimi.ingsw.dto.dto.Deck.SmallDeckDTO;
import it.polimi.ingsw.model.Card.*;

/**
 * Represents the deck used in the building phase of the game; later it's used as a game deck during the flying phase.
 * In the building phase, if the game is not trial, there are exactly 4 instances of this class that converges in only
 * one instance when the last timer ends. If the game is trial exists only one instance of this class.
 *
 * @author Alessandro Palliccia
 */
public class SmallDeck extends Deck implements Serializable {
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

    /**
     * Merges two decks into one
     *
     * @param deck
     * @return the merged SmallDeck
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


    public SmallDeckDTO toDTO() {
        SmallDeckDTO dto = new SmallDeckDTO();
        if (cards != null)
            dto.setCards(cards.stream().map(Card::toDTO).collect(Collectors.toCollection(ArrayList::new)));
        return dto;
    }


}
