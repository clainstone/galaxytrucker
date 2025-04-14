package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.Visitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Giosia Pacilli
 */

public class AbandonedShipCardTest {
    private AbandonedShipCard card;

    @BeforeEach
    public void setUp() {
        card = new AbandonedShipCard();
    }

    @Test
    public void testSetterGetter() {
        card.setGainedCredits("2");
        assertTrue(card.getGainedCredits().isPresent());
        assertEquals(2, card.getGainedCredits().get());

        card.setGainedCredits("3");
        assertTrue(card.getGainedCredits().isPresent());
        assertEquals(3, card.getGainedCredits().get());

        card.setGainedCredits("1");
        assertTrue(card.getGainedCredits().isPresent());
        assertEquals(1, card.getGainedCredits().get());

        card.setLostCrewMembers(2);
        assertTrue(card.getLostCrewMembers().isPresent());
        assertEquals(2, card.getLostCrewMembers().get());

    }

    //Temp Visitor for Testing

    public static class TestVisitor extends Visitor {
        boolean visited = false;

        public TestVisitor() {
            super(null);
        }

        @Override
        public void visit(AbandonedShipCard card) {
            visited = true;
        }
    }
}
