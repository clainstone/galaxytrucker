package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.Visitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Giosia Pacilli
 */

public class EpidemicCardTest {
    EpidemicCard epidemicCard;

    @BeforeEach
    public void setUp() {
        epidemicCard = new EpidemicCard();
    }

    @Test
    public void testAcceptVisitor() {
        TestVisitor visitor = new TestVisitor();
        epidemicCard.accept(visitor);
        assertTrue(visitor.visited);
    }

    //Temp Visitor for Testing
    public static class TestVisitor extends Visitor {
        boolean visited = false;

        public TestVisitor() {
            super(null);
        }

        @Override
        public void visit(EpidemicCard card) {
            visited = true;
        }
    }
}
