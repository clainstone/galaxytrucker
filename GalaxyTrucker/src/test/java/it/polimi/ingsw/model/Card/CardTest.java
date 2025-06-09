package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.client.tui.PrintVisitor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CardTest {

    private static class FakeCard extends Card {

        @Override
        public void accept(CardVisitor visitor) {
            //Non serve
        }

        @Override
        public void accept(AttributeExtractorVisitor attributeExtractorVisitor) {

        }

        @Override
        public void accept(PrintVisitor printVisitor) {

        }

        @Override
        public CardDTO getDTO() {
            return null;
        }
    }

    Card testCard = new FakeCard();

    @Test
    public void testGetSetCard() {
        testCard.setLevel(CardLevel.ONE);
        assertEquals(CardLevel.ONE, testCard.getLevel());
    }

    @Test
    public void testSetSetCard() {
        testCard.setName("Test");
        assertEquals("Test", testCard.getName());
    }

    @Test
    public void testUniqueID() {
        testCard.setUniqueID("Test01");
        assertEquals("Test01", testCard.getUniqueID());
    }

    @Test
    public void testIsTrialRunCard() {
        testCard.setIsTrialRunCard(Boolean.TRUE);
        assertTrue(testCard.isTrialRunCard());
    }
}
