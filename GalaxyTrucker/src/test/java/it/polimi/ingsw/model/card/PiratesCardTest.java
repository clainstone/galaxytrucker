package it.polimi.ingsw.model.card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

/**
 * @author Giosia Pacilli
 */

public class PiratesCardTest {
    PiratesCard piratesCard;

    @BeforeEach
    public void setUp() {
        piratesCard = new PiratesCard();
    }

    @Test
    public void testPiratesCard() {
        ArrayList<CannonFire> shotsList = new ArrayList<>();
        CannonFire cannonFire = new CannonFire();
        shotsList.add(cannonFire);
        piratesCard.setShotsList(shotsList);
        assertFalse(piratesCard.getShotsList().isEmpty());
        assertEquals(1, piratesCard.getNumOfShots());
        assertTrue(piratesCard.getShotsList().contains(cannonFire));
    }

    @Test
    public void testAcceptVisitor() {
        TestVisitor visitor = new TestVisitor();
        piratesCard.accept(visitor);
        assertTrue(visitor.visited);
    }

    //Temp Visitor for Testing
    public static class TestVisitor extends Visitor {
        boolean visited = false;

        public TestVisitor() {
            super(null);
        }

        @Override
        public void visit(PiratesCard card) {
            visited = true;
        }
    }
}
