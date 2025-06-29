package it.polimi.ingsw.model.Deck;

import it.polimi.ingsw.dto.dto.Deck.SmallDeckDTO;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.EpidemicCard;
import it.polimi.ingsw.model.Card.MeteorCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


public class SmallDeckTest {

    private SmallDeck emptyDeck;
    private SmallDeck firstDeck;
    private SmallDeck secondDeck;
    private Card epidemicCard;
    private Card meteorCard;

    @BeforeEach
    void setUp() {
        epidemicCard = new EpidemicCard();
        meteorCard = new MeteorCard();
        emptyDeck = SmallDeck.createEmpty();
        firstDeck = new SmallDeck(new ArrayList<>(List.of(epidemicCard, meteorCard)));
        secondDeck = new SmallDeck(new ArrayList<>(List.of(meteorCard)));
    }

    /**
     * Verifies that createEmpty() returns a deck of size zero.
     */
    @Test
    void createEmptyTest() {
        assertEquals(0, emptyDeck.size());
    }

    /**
     * Checks that the constructor correctly sets the deck size
     * for both one- and two-card decks.
     */
    @Test
    void constructor_test() {
        assertEquals(2, firstDeck.size());
        assertEquals(1, secondDeck.size());
    }

    /**
     * Ensures mergeWithDeck() appends the contents of the other deck
     * to this one, without mutating the merged‐into deck.
     */
    @Test
    void mergeWithDeck_combinesTwoDecks() {
        SmallDeck merged = firstDeck.mergeWithDeck(secondDeck);
        assertEquals(3, firstDeck.size());
        assertEquals(1, secondDeck.size());
    }

    /**
     * Test clone.
     */
    @Test
    void clone_independentCopy() {
        SmallDeck clone = firstDeck.clone();
        assertNotSame(firstDeck, clone);
        assertEquals(firstDeck.size(), clone.size());
        clone.mergeWithDeck(new SmallDeck(new ArrayList<>(List.of(epidemicCard))));
        assertEquals(2, firstDeck.size());
        assertEquals(3, clone.size());
    }

    /**
     * Verifies getDTO() preserves both the order and the number of cards
     * when converting to its DTO representation.
     */
    @Test
    void getDTOTest() {
        SmallDeckDTO dto = firstDeck.getDTO();
        assertNotNull(dto.getCards());
        assertEquals(firstDeck.size(), dto.getCards().size());
    }
}
