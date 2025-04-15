package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.Visitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Giosia Pacilli
 */

public class SlaversCardTest {
    private SlaversCard slaversCard;

    @BeforeEach
    public void setUp() {
        slaversCard = new SlaversCard();
    }

    @Test
    public void testSetterGetter() {
        slaversCard.setLostDays(2);
        assertTrue(slaversCard.getLostDays().isPresent());
        assertEquals(2, slaversCard.getLostDays().get());

        slaversCard.setGainedCredits(3);
        assertTrue(slaversCard.getGainedCredits().isPresent());
        assertEquals(3, slaversCard.getGainedCredits().get());

        slaversCard.setRequiredCrewMembers(1);
        assertTrue(slaversCard.getRequiredCrewMembers().isPresent());
        assertEquals(1, slaversCard.getRequiredCrewMembers().get());

        slaversCard.setLostCrewMembers(2);
        assertTrue(slaversCard.getLostCrewMembers().isPresent());
        assertEquals(2, slaversCard.getLostCrewMembers().get());
    }

    @Test
    public void testAcceptVisitor() {
        TestVisitor visitor = new TestVisitor();
        slaversCard.accept(visitor);
        assertTrue(visitor.visited);
    }

    //Temp Visitor for Testing

    public static class TestVisitor extends Visitor {
        boolean visited = false;

        public TestVisitor() {
            super(null);
        }

        @Override
        public void visit(SlaversCard card) {
            visited = true;
        }
    }
}