package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.EpidemicCardDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;


/**
 * @author Giosia Pacilli
 */

public class EpidemicCardTest {
    EpidemicCard epidemicCard;

    @BeforeEach
    void setUp() {
        epidemicCard = new EpidemicCard();
    }

    /**
     * Test that accept(CardVisitor) calls visit(this).
     */
    @Test
    void testAcceptCardVisitor() {
        CardVisitor visitor = mock(CardVisitor.class);
        epidemicCard.accept(visitor);
        verify(visitor).visit(epidemicCard);
    }

    /**
     * Test that accept(AttributeExtractorVisitor) calls visit(this).
     */
    @Test
    void testAcceptAttributeExtractorVisitor() {
        AttributeExtractorVisitor visitor = mock(AttributeExtractorVisitor.class);
        epidemicCard.accept(visitor);
        verify(visitor).visit(epidemicCard);
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        epidemicCard.accept(visitor);
        verify(visitor).visit(epidemicCard);
    }

    /**
     * Test that getDTO() returns an EpidemicCardDTO with base fields.
     */
    @Test
    void testGetDTO() {
        epidemicCard.setName("EpiCard");
        CardDTO baseDto = epidemicCard.getDTO();
        EpidemicCardDTO dto = (EpidemicCardDTO) baseDto;
        assertEquals("EpiCard", dto.getName());
    }

}
