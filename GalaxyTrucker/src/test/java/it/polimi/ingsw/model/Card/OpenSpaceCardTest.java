package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.OpenSpaceCardDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Giosia Pacilli
 */

public class OpenSpaceCardTest {
    OpenSpaceCard openSpaceCard;

    @BeforeEach
    void setUp() {
        openSpaceCard = new OpenSpaceCard();
    }

    /**
     * Test that accept(CardVisitor) calls visit(this).
     */
    @Test
    void testAcceptCardVisitor() {
        CardVisitor visitor = mock(CardVisitor.class);
        openSpaceCard.accept(visitor);
        verify(visitor).visit(openSpaceCard);
    }

    /**
     * Test that accept(AttributeExtractorVisitor) calls visit(this).
     */
    @Test
    void testAcceptAttributeExtractorVisitor() {
        AttributeExtractorVisitor visitor = mock(AttributeExtractorVisitor.class);
        openSpaceCard.accept(visitor);
        verify(visitor).visit(openSpaceCard);
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        openSpaceCard.accept(visitor);
        verify(visitor).visit(openSpaceCard);
    }

    /**
     * Test that getDTO() returns an OpenSpaceCardDTO with correct name.
     */
    @Test
    void testGetDTO() {
        openSpaceCard.setName("OpenTest");
        CardDTO baseDto = openSpaceCard.getDTO();
        OpenSpaceCardDTO dto = (OpenSpaceCardDTO) baseDto;
        assertEquals("OpenTest", dto.getName());
    }
}