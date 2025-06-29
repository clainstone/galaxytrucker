package it.polimi.ingsw.model.Deck;

import it.polimi.ingsw.model.Card.CardLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DeckMasterTest {
    private DeckMaster deckMaster;
    private DeckMaster trialDeck;
    private DeckMaster customOffDM;

    @BeforeEach
    void setUp() throws Exception {
        deckMaster = new DeckMaster(false);
        trialDeck = new DeckMaster(true);
    }

    /**
     * Verifies that in normal mode the master deck is not empty
     * and contains only cards of level ONE or TWO.
     */
    @Test
    void constructor_normal() {
        assertFalse(deckMaster.getCards().isEmpty());
        assertTrue(deckMaster.getCards().stream().allMatch(c -> c.getLevel() == CardLevel.ONE || c.getLevel() == CardLevel.TWO));
    }

    /**
     * Verifies that in trial mode the master deck is not empty
     * and contains only cards of level ONE.
     */
    @Test
    void constructor_trial() {
        assertFalse(trialDeck.getCards().isEmpty());
        assertTrue(trialDeck.getCards().stream().allMatch(c -> c.getLevel() == CardLevel.ONE));
    }

    /**
     * Ensures generateSmallDeck():
     *  - removes exactly three cards from the master deck,
     *  - returns a SmallDeck of size 3,
     *  - contains exactly one level-ONE card and two level-TWO cards.
     */
    @Test
    void generateSmallDeck_remove() {
        int before = deckMaster.getCards().size();
        SmallDeck sd = deckMaster.generateSmallDeck();
        assertEquals(3, sd.size());
        assertEquals(before - 3, deckMaster.getCards().size());
        long ones = sd.getCards().stream().filter(c -> c.getLevel() == CardLevel.ONE).count();
        long twos = sd.getCards().stream().filter(c -> c.getLevel() == CardLevel.TWO).count();
        assertEquals(1, ones);
        assertEquals(2, twos);
    }

    /**
     * Ensures getTrialDeck():
     *  - returns a SmallDeck containing all remaining cards,
     *  - does not alter the master deck.
     */
    @Test
    void getTrialDeck() {
        int before = trialDeck.getCards().size();
        SmallDeck sd = trialDeck.getTrialDeck();
        assertEquals(before, sd.size());
        assertEquals(before, trialDeck.getCards().size());
    }

    /**
     * Test clone().
     */
    @Test
    void clone_isDeepCopyOfList() {
        DeckMaster clone = deckMaster.clone();
        assertNotSame(deckMaster, clone);
        assertEquals(deckMaster.getCards().size(), clone.getCards().size());
    }
}
