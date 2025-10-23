package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.SlaversCardDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Giosia Pacilli
 */

public class SlaversCardTest {
    private SlaversCard slaversCard;

    @BeforeEach
    void setUp() {
        slaversCard = new SlaversCard();
    }

    /**
     * Test setter and getter.
     */
    @Test
    void testSetterGetter() {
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

    /**
     * Test that accept(CardVisitor) calls visit(this).
     */
    @Test
    void testAcceptCardVisitor() {
        CardVisitor visitor = mock(CardVisitor.class);
        slaversCard.accept(visitor);
        verify(visitor).visit(slaversCard);
    }

    /**
     * Test that accept(AttributeExtractorVisitor) calls visit(this).
     */
    @Test
    void testAcceptAttributeExtractorVisitor() {
        AttributeExtractorVisitor visitor = mock(AttributeExtractorVisitor.class);
        slaversCard.accept(visitor);
        verify(visitor).visit(slaversCard);
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        slaversCard.accept(visitor);
        verify(visitor).visit(slaversCard);
    }

    /**
     * Test getDTO().
     */
    @Test
    void testGetDTO() {
        slaversCard.setName("testCardName");
        slaversCard.setLostDays(1);
        slaversCard.setGainedCredits(2);
        slaversCard.setRequiredCrewMembers(3);
        slaversCard.setLostCrewMembers(4);

        CardDTO cardDTO = slaversCard.getDTO();
        SlaversCardDTO dto = (SlaversCardDTO) cardDTO;

        assertEquals("testCardName", dto.getName());
        assertEquals(1, dto.getLostDays());
        assertEquals(2, dto.getGainedCredits());
        assertEquals(3, dto.getRequiredCrewMembers());
        assertEquals(4, dto.getLostCrewMembers());
    }

}