package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.StardustCardDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Giosia Pacilli
 */

public class StardustCardTest {
    StardustCard stardustCard;

/*================================PUBBLIC METHODS AREA==================================*/
    @BeforeEach
    public void setUp() {
        stardustCard = new StardustCard();
    }

    /**
     * Test that accept(CardVisitor) calls visit(this).
     */
    @Test
    public void testAcceptCardVisitor() {
        CardVisitor visitor = mock(CardVisitor.class);
        stardustCard.accept(visitor);
        verify(visitor).visit(stardustCard);
    }

    /**
     * Test that accept(AttributeExtractorVisitor) calls visit(this).
     */
    @Test
    public void testAcceptAttributeExtractorVisitor() {
        AttributeExtractorVisitor visitor = mock(AttributeExtractorVisitor.class);
        stardustCard.accept(visitor);
        verify(visitor).visit(stardustCard);
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    public void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        stardustCard.accept(visitor);
        verify(visitor).visit(stardustCard);
    }

    /**
     * Test getDTO().
     */
    @Test
    public void testGetDTO() {
        stardustCard.setName("testname");
        CardDTO cardDTO = stardustCard.getDTO();
        StardustCardDTO dto = (StardustCardDTO) cardDTO;
        assertEquals("testname", dto.getName());
    }
}
