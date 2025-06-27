package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.dto.dto.Card.AbandonedShipCardDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CardTest {

    Card card = new AbandonedShipCard();

    /**
     * Test getter and setter card.
     */
    @Test
    void testGetSetCard() {
        card.setLevel(CardLevel.ONE);
        card.setName("Test");
        card.setUniqueID("Test01");
        card.setIsTrialRunCard(Boolean.TRUE);
        assertEquals(CardLevel.ONE, card.getLevel());
        assertEquals("Test", card.getName());
        assertEquals("Test01", card.getUniqueID());
        assertTrue(card.isTrialRunCard());
    }

    /**
     * Test getDTO.
     */
    @Test
    void getDTO_Test() {
        card.setName("Ship");
        card.setLevel(CardLevel.ONE);
        card.setIsTrialRunCard(false);
        card.setUniqueID("ABC");

        AbandonedShipCardDTO dto = (AbandonedShipCardDTO) card.getDTO();
        assertEquals("Ship", dto.getName());
        assertEquals(CardLevel.ONE, dto.getLevel());
        assertFalse(dto.getEntity().getIsTrialRunCard());
        assertEquals("ABC", dto.getUniqueID());
    }

    /**
     * equals() test.
     */
    @Test
    void equals_Test() {
        card.setUniqueID("X");
        AbandonedShipCard same = new AbandonedShipCard();
        same.setUniqueID("X");
        AbandonedShipCard different = new AbandonedShipCard();
        different.setUniqueID("Y");

        assertEquals(card, card);
        assertTrue(card.equals(same) && same.equals(card));
        assertNotEquals(card, different);
        assertNotEquals(null, card);
    }
}
