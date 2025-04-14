package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.Visitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Giosia Pacilli
 */

public class AbandonedShipCardTest {
    private AbandonedShipCard abandonedShipCard;

    @BeforeEach
    public void setUp() {
        abandonedShipCard = new AbandonedShipCard();
    }

    @Test
    public void testSetterGetter() {
        abandonedShipCard.setLostDays(2);
        assertTrue(abandonedShipCard.getLostDays().isPresent());
        assertEquals(2, abandonedShipCard.getLostDays().get());

        abandonedShipCard.setGainedCredits(3);
        assertTrue(abandonedShipCard.getGainedCredits().isPresent());
        assertEquals(3, abandonedShipCard.getGainedCredits().get());

        abandonedShipCard.setRequiredCrewMembers(1);
        assertTrue(abandonedShipCard.getRequiredCrewMembers().isPresent());
        assertEquals(1, abandonedShipCard.getRequiredCrewMembers().get());

        abandonedShipCard.setLostCrewMembers(2);
        assertTrue(abandonedShipCard.getLostCrewMembers().isPresent());
        assertEquals(2, abandonedShipCard.getLostCrewMembers().get());
    }

    @Test
    public void testAcceptVisitor() {
        TestVisitor visitor = new TestVisitor();
        abandonedShipCard.accept(visitor);
        assertTrue(visitor.visited);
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
