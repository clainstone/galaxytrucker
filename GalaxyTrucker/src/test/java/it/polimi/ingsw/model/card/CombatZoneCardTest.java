package it.polimi.ingsw.model.card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Giosia Pacilli
 */

public class CombatZoneCardTest {

    CombatZoneCard combatZoneCard;

    @BeforeEach
    public void setUp() {
        combatZoneCard = new CombatZoneCard();
    }

    @Test
    public void testCriterion() {
        combatZoneCard.setFirstCriterion(Criterion.CREW);
        assertEquals(Criterion.CREW, combatZoneCard.getFirstCriterion());
        combatZoneCard.setSecondCriterion(Criterion.ENGINEPOWER);
        assertEquals(Criterion.ENGINEPOWER, combatZoneCard.getSecondCriterion());
        combatZoneCard.setThirdCriterion(Criterion.FIREPOWER);
        assertEquals(Criterion.FIREPOWER, combatZoneCard.getThirdCriterion());
    }

    @Test
    public void testPenalty() {
        Penalty penalty = new Penalty();
        Penalty penalty1 = new Penalty();
        Penalty penalty2 = new Penalty();

        combatZoneCard.setFirstPenalty(penalty);
        combatZoneCard.setSecondPenalty(penalty1);
        combatZoneCard.setThirdPenalty(penalty2);
        assertEquals(penalty, combatZoneCard.getFirstPenalty());
        assertEquals(penalty1, combatZoneCard.getSecondPenalty());
        assertEquals(penalty2, combatZoneCard.getThirdPenalty());
    }

    @Test
    public void testAcceptVisitor() {
        TestVisitor visitor = new TestVisitor();
        combatZoneCard.accept(visitor);
        assertTrue(visitor.visited);
    }

    //Temp Visitor for Testing
    public static class TestVisitor extends Visitor {
        boolean visited = false;

        public TestVisitor() {
            super(null);
        }

        @Override
        public void visit(CombatZoneCard card) {
            visited = true;
        }
    }

}
