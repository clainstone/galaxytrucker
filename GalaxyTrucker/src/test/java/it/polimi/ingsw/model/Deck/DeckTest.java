package it.polimi.ingsw.model.Deck;

import it.polimi.ingsw.model.Card.Card;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class DeckTest {
    private Deck deck;
    private Card c1, c2, c3;

    @BeforeEach
    void setUp() {
        DeckMaster master = new DeckMaster(true);
        SmallDeck trial = master.getTrialDeck();
        List<Card> pool = trial.getCards();
        c1 = pool.get(0);
        c2 = pool.get(1);
        c3 = pool.get(2);

        deck = new Deck();
        ArrayList<Card> initial = new ArrayList<>(List.of(c1, c2, c3));
        deck.setCards(initial);
    }

    @Test
    void getCards_returnsCopy() {
        List<Card> copy = deck.getCards();
        assertEquals(3, copy.size());
        copy.removeFirst();
        assertEquals(3, deck.getCards().size());
    }

    @Test
    void isEmptyDeck() {
        assertFalse(deck.isEmpty());
        deck.setCards(new ArrayList<>());
        assertTrue(deck.isEmpty());
    }

    @Test
    void getFirstCard_removeFirstCard() {
        assertSame(c1, deck.getFirstCard());
        deck.removeFirstCard();
        assertSame(c2, deck.getFirstCard());
    }

    @Test
    void getFirstCard_emptyDeck_throwsException() {
        deck.setCards(new ArrayList<>());
        assertThrows(NoSuchElementException.class, deck::getFirstCard);
    }

    @Test
    void removeFirstCard_emptyDeck_throwsException() {
        deck.setCards(new ArrayList<>());
        assertThrows(NoSuchElementException.class, deck::removeFirstCard);
    }

    @Test
    void mix_changesOrder_randomly() {
        List<String> before = deck.getCards().stream().map(Card::getUniqueID).toList();
        deck.mix();
        List<String> after = deck.getCards().stream().map(Card::getUniqueID).toList();
        if (before.equals(after)) {
            deck.mix();
            after = deck.getCards().stream().map(Card::getUniqueID).toList();
        }
        assertNotEquals(before, after);
    }

    @Test
    void clone_independentCopy() {
        Deck clone = deck.clone();
        assertNotSame(deck, clone);
        assertNotSame(deck.getCards(), clone.getCards());
        assertEquals(deck.getCards(), clone.getCards());

        clone.removeFirstCard();
        assertEquals(3, deck.getCards().size());
        assertEquals(2, clone.getCards().size());
    }
}
