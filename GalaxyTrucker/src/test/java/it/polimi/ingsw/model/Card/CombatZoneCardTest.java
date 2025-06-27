package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CombatZoneCardDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Giosia Pacilli
 */

public class CombatZoneCardTest {

    CombatZoneCard combatZoneCard;

    @BeforeEach
    void setUp() {
        combatZoneCard = new CombatZoneCard();
    }

    /**
     * Test getter and setter.
     */
    @Test
    void testPenalty() {
        Penalty penalty = new Penalty();
        Criterion first = Criterion.FIREPOWER;
        Penalty penalty1 = new Penalty();
        Criterion second = Criterion.CREW;
        Penalty penalty2 = new Penalty();
        Criterion third = Criterion.ENGINEPOWER;

        combatZoneCard.setFirstPenalty(penalty);
        combatZoneCard.setFirstCriterion(Criterion.FIREPOWER);
        combatZoneCard.setSecondPenalty(penalty1);
        combatZoneCard.setSecondCriterion(Criterion.CREW);
        combatZoneCard.setThirdPenalty(penalty2);
        combatZoneCard.setThirdCriterion(Criterion.ENGINEPOWER);
        assertEquals(penalty, combatZoneCard.getFirstPenalty());
        assertEquals(first, combatZoneCard.getFirstCriterion());
        assertEquals(penalty1, combatZoneCard.getSecondPenalty());
        assertEquals(second, combatZoneCard.getSecondCriterion());
        assertEquals(penalty2, combatZoneCard.getThirdPenalty());
        assertEquals(third, combatZoneCard.getThirdCriterion());
    }

    /**
     * Test that accept(CardVisitor) calls visit(this).
     */
    @Test
    void testAcceptCardVisitor() {
        CardVisitor visitor = mock(CardVisitor.class);
        combatZoneCard.accept(visitor);
        verify(visitor).visit(combatZoneCard);
    }

    /**
     * Test that accept(AttributeExtractorVisitor) calls visit(this).
     */
    @Test
    void testAcceptAttributeExtractorVisitor() {
        AttributeExtractorVisitor visitor = mock(AttributeExtractorVisitor.class);
        combatZoneCard.accept(visitor);
        verify(visitor).visit(combatZoneCard);
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        combatZoneCard.accept(visitor);
        verify(visitor).visit(combatZoneCard);
    }

    /**
     * Test that getDTO().
     */
    @Test
    void testGetDTO() {
        combatZoneCard.setName("Name");
        combatZoneCard.setFirstCriterion(Criterion.CREW);
        combatZoneCard.setSecondCriterion(Criterion.ENGINEPOWER);
        combatZoneCard.setThirdCriterion(Criterion.FIREPOWER);

        Penalty p1 = new Penalty();
        p1.setType(PenaltyType.CREW);
        Penalty p2 = new Penalty();
        p2.setType(PenaltyType.DAYS);
        Penalty p3 = new Penalty();
        p3.setType(PenaltyType.GOODS);
        combatZoneCard.setFirstPenalty(p1);
        combatZoneCard.setSecondPenalty(p2);
        combatZoneCard.setThirdPenalty(p3);

        CombatZoneCardDTO dto = (CombatZoneCardDTO) combatZoneCard.getDTO();
        assertEquals("Name", dto.getName());
        assertEquals(Criterion.CREW, dto.getFirstCriterion());
        assertEquals(Criterion.ENGINEPOWER, dto.getSecondCriterion());
        assertEquals(Criterion.FIREPOWER, dto.getThirdCriterion());
        assertEquals(combatZoneCard.getFirstPenalty().getType(), dto.getFirstPenalty().getType());
        assertEquals(combatZoneCard.getSecondPenalty().getType(), dto.getSecondPenalty().getType());
        assertEquals(combatZoneCard.getThirdPenalty().getType(), dto.getThirdPenalty().getType());
    }
}
