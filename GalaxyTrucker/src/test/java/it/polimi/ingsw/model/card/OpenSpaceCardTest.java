package it.polimi.ingsw.model.card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Giosia Pacilli
 */

public class OpenSpaceCardTest {
    OpenSpaceCard openSpaceCard;

    @BeforeEach
    public void setUp() {
        openSpaceCard = new OpenSpaceCard();
    }

    @Test
    public void testAcceptVisitor() {
        TestVisitor visitor = new TestVisitor();
        openSpaceCard.accept(visitor);
        assertTrue(visitor.visited);
    }

    //Temp Visitor for Testing
    public static class TestVisitor extends Visitor {
        boolean visited = false;

        public TestVisitor() {
            super(null);
        }

        @Override
        public void visit(OpenSpaceCard card) {
            visited = true;
        }
    }
}