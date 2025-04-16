package it.polimi.ingsw.model.card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

/**
 * @author Giosia Pacilli
 */

public class MeteorCardTest {
    private MeteorCard meteorCard;

    @BeforeEach
    public void setUp() {
        meteorCard = new MeteorCard();
    }

    @Test
    public void meteorCardTest(){
        ArrayList<Meteor> meteors = new ArrayList<>();

        meteors.add(new Meteor());
        meteors.add(new Meteor());
        meteors.add(new Meteor());
        meteors.add(new Meteor());

        meteorCard.setMeteorsList(meteors);
        assertFalse(meteorCard.getMeteorsList().isEmpty());
        assertEquals(4, meteorCard.getNumOfMeteors());
        assertEquals(meteors, meteorCard.getMeteorsList());
    }

    @Test
    public void testAcceptVisitor() {
        TestVisitor visitor = new TestVisitor();
        meteorCard.accept(visitor);
        assertTrue(visitor.visited);
    }

    //Temp Visitor for Testing
    public static class TestVisitor extends Visitor {
        boolean visited = false;

        public TestVisitor() {
            super(null);
        }

        @Override
        public void visit(MeteorCard card) {
            visited = true;
        }
    }
}
