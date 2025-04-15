package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.Visitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Giosia Pacilli
 */

public class SabotageCardTest {
    SabotageCard sabotageCard;

    @BeforeEach
    public void setUp() {
        sabotageCard = new SabotageCard();
    }

    @Test
    public void testAcceptVisitor() {
        TestVisitor visitor = new TestVisitor();
        sabotageCard.accept(visitor);
        assertTrue(visitor.visited);
    }

    //Temp Visitor for Testing
    public static class TestVisitor extends Visitor {
        boolean visited = false;

        public TestVisitor() {
            super(null);
        }

        @Override
        public void visit(SabotageCard card) {
            visited = true;
        }
    }
}
