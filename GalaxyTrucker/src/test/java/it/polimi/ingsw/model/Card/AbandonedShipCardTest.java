package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.AbandonedShipCardDTO;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * @author Giosia Pacilli
 */

public class AbandonedShipCardTest {
    private AbandonedShipCard card;

    @BeforeEach
    public void setUp() {
        card = new AbandonedShipCard();
    }

    @Test
    public void testSetterGetter() {
        card.setLostDays(2);
        assertTrue(card.getLostDays().isPresent());
        assertEquals(2, card.getLostDays().get());

        card.setGainedCredits(3);
        assertTrue(card.getGainedCredits().isPresent());
        assertEquals(3, card.getGainedCredits().get());

        card.setRequiredCrewMembers(1);
        assertTrue(card.getRequiredCrewMembers().isPresent());
        assertEquals(1, card.getRequiredCrewMembers().get());

        card.setLostCrewMembers(2);
        assertTrue(card.getLostCrewMembers().isPresent());
        assertEquals(2, card.getLostCrewMembers().get());
    }

    /**
     * Test that getDTO returns an AbandonedShipCardDTO with base fields populated.
     */
    @Test
    void getDTO_Test() {
        card.setLostDays(3);
        card.setGainedCredits(5);

        AbandonedShipCardDTO asDto = (AbandonedShipCardDTO) card.getDTO();
        assertEquals(3, asDto.getLostDays());
        assertEquals(5, asDto.getGainedCredits());
    }

    /**
     * accept(CardVisitor) should call CardVisitor.visit(this).
     */
    @Test
    void accept_cardVisitor_delegatesToVisit() {
        CardVisitor fake = mock(CardVisitor.class);
        card.accept(fake);
        verify(fake).visit(card);
    }

    /**
     * accept(AttributeExtractorVisitor) should call AttributeExtractorVisitor.visit(this).
     */
    @Test
    void accept_attributeExtractorVisitor_delegatesToVisit() {
        AttributeExtractorVisitor fake = mock(AttributeExtractorVisitor.class);
        card.accept(fake);
        verify(fake).visit(card);
    }

    /**
     * accept(PrintVisitor) should call PrintVisitor.visit(this).
     */
    @Test
    void accept_printVisitor_delegatesToVisit() {
        PrintVisitor fake = mock(PrintVisitor.class);
        card.accept(fake);
        verify(fake).visit(card);
    }

}
