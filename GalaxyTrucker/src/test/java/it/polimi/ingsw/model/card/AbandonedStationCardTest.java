package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.AbandonedStationCardDTO;
import it.polimi.ingsw.model.Goods.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * @author Giosia Pacilli
 */

public class AbandonedStationCardTest {
    private AbandonedStationCard card;

    @BeforeEach
    public void setUp() {
        card = new AbandonedStationCard();
    }

    /**
     * Test basic setters/getters.
     */
    @Test
    public void testAbandonedStationCard() {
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
     * Test goodsList setter/getter.
     */
    @Test
    public void testGoodsList() {
        ArrayList<Goods> goodsList = new ArrayList<>();
        goodsList.add(new Goods(GoodsColor.RED));
        goodsList.add(new Goods(GoodsColor.BLUE));
        goodsList.add(new Goods(GoodsColor.GREEN));
        goodsList.add(new Goods(GoodsColor.YELLOW));

        card.setGoodsList(goodsList);

        assertFalse(card.getGoodsList().isEmpty());
        assertEquals(4, card.getGoodsList().size());
        assertEquals(GoodsColor.RED, card.getGoodsList().getFirst().getColor());
        assertEquals(GoodsColor.YELLOW, card.getGoodsList().get(3).getColor());
    }

    /**
     * getDTO should include goodsList and base fields.
     */
    @Test
    public void getDTO_includesGoodsAndFields() {
        card.setLostDays(5);
        card.setGainedCredits(7);
        card.setRequiredCrewMembers(2);
        card.setLostCrewMembers(1);
        ArrayList<Goods> goodsList = new ArrayList<>();
        goodsList.add(new Goods(GoodsColor.GREEN));
        card.setGoodsList(goodsList);
        AbandonedStationCardDTO dto = (AbandonedStationCardDTO) card.getDTO();

        assertEquals(5, dto.getLostDays());
        assertEquals(7, dto.getGainedCredits());
        assertEquals(2, dto.getRequiredCrewMembers());
        assertEquals(1, dto.getLostCrewMembers());
        assertNotNull(dto.getGoodsList());
        assertEquals(1, dto.getGoodsList().size());
        assertEquals(GoodsColor.GREEN, dto.getGoodsList().getFirst().getColor());
    }

    /**
     * accept(CardVisitor) should call CardVisitor.visit(this).
     */
    @Test
    public void accept_cardVisitor_delegatesToVisit() {
        CardVisitor fake = mock(CardVisitor.class);
        card.accept(fake);
        verify(fake).visit(card);
    }

    /**
     * accept(AttributeExtractorVisitor) should call AttributeExtractorVisitor.visit(this).
     */
    @Test
    public void accept_attributeExtractorVisitor_delegatesToVisit() {
        AttributeExtractorVisitor fake = mock(AttributeExtractorVisitor.class);
        card.accept(fake);
        verify(fake).visit(card);
    }

    /**
     * accept(PrintVisitor) should call PrintVisitor.visit(this).
     */
    @Test
    public void accept_printVisitor_delegatesToVisit() {
        PrintVisitor fake = mock(PrintVisitor.class);
        card.accept(fake);
        verify(fake).visit(card);
    }
}

