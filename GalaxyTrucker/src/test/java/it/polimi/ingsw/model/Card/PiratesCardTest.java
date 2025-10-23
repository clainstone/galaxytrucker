package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.PiratesCardDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Giosia Pacilli
 */

public class PiratesCardTest {
    PiratesCard piratesCard;

/*================================PUBBLIC METHODS AREA==================================*/
    @BeforeEach
    public void setUp() {
        piratesCard = new PiratesCard();
    }

    /**
     * Test setter and getter for shots list and number of shots.
     */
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

    /**
     * Test that accept(CardVisitor) calls visit(this).
     */
    @Test
    void testAcceptCardVisitor() {
        CardVisitor visitor = mock(CardVisitor.class);
        piratesCard.accept(visitor);
        verify(visitor).visit(piratesCard);
    }

    /**
     * Test that accept(AttributeExtractorVisitor) calls visit(this).
     */
    @Test
    void testAcceptAttributeExtractorVisitor() {
        AttributeExtractorVisitor visitor = mock(AttributeExtractorVisitor.class);
        piratesCard.accept(visitor);
        verify(visitor).visit(piratesCard);
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        piratesCard.accept(visitor);
        verify(visitor).visit(piratesCard);
    }

    /**
     * Test getDTO().
     */
    @Test
    void testGetDTO() {
        piratesCard.setName("PirateFun");
        ArrayList<CannonFire> shotsList = new ArrayList<>();
        CannonFire cannonFire = new CannonFire(Direction.LEFT, Size.BIG);
        shotsList.add(cannonFire);
        piratesCard.setShotsList(shotsList);

        CardDTO baseDto = piratesCard.getDTO();
        PiratesCardDTO dto = (PiratesCardDTO) baseDto;

        assertEquals("PirateFun", dto.getName());
        assertNotNull(dto.getShotsList());
        assertEquals(1, dto.getShotsList().size());
        assertEquals(cannonFire, dto.getShotsList().getFirst());
    }

}
