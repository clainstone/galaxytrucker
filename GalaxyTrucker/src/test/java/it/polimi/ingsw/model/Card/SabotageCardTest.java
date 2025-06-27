package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.SabotageCardDTO;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * @author Giosia Pacilli
 */

public class SabotageCardTest {
    SabotageCard sabotageCard;

    @BeforeEach
    public void setUp() {
        sabotageCard = new SabotageCard();
    }

    /**
     * Test that accept(CardVisitor) calls visit(this).
     */
    @Test
    void testAcceptCardVisitor() {
        CardVisitor visitor = mock(CardVisitor.class);
        sabotageCard.accept(visitor);
        verify(visitor).visit(sabotageCard);
    }

    /**
     * Test that accept(AttributeExtractorVisitor) calls visit(this).
     */
    @Test
    void testAcceptAttributeExtractorVisitor() {
        AttributeExtractorVisitor visitor = mock(AttributeExtractorVisitor.class);
        sabotageCard.accept(visitor);
        verify(visitor).visit(sabotageCard);
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        sabotageCard.accept(visitor);
        verify(visitor).visit(sabotageCard);
    }

    /**
     * Test getDTO().
     */
    @Test
    void testGetDTO() {
        sabotageCard.setName("testName");
        CardDTO cardDTO = sabotageCard.getDTO();
        SabotageCardDTO dto = (SabotageCardDTO) cardDTO;
        assertEquals("testName", dto.getName());
    }
}
