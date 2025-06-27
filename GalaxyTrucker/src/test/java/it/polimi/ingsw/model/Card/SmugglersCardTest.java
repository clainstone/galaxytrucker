package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.SmugglersCardDTO;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;


public class SmugglersCardTest {
    private SmugglersCard smugglersCard;

    @BeforeEach
    void setUp() {
        smugglersCard = new SmugglersCard();
    }

    /**
     * Test setter and getters.
     */
    @Test
    void testSmugglersCard() {
        smugglersCard.setLostDays(2);
        assertTrue(smugglersCard.getLostDays().isPresent());
        assertEquals(2, smugglersCard.getLostDays().get());

        smugglersCard.setGainedCredits(3);
        assertTrue(smugglersCard.getGainedCredits().isPresent());
        assertEquals(3, smugglersCard.getGainedCredits().get());

        smugglersCard.setRequiredCrewMembers(1);
        assertTrue(smugglersCard.getRequiredCrewMembers().isPresent());
        assertEquals(1, smugglersCard.getRequiredCrewMembers().get());

        smugglersCard.setLostCrewMembers(2);
        assertTrue(smugglersCard.getLostCrewMembers().isPresent());
        assertEquals(2, smugglersCard.getLostCrewMembers().get());
    }

    /**
     * Test setter and getters.
     */
    @Test
    void testRewardGoodsList() {
        ArrayList<Goods> rewardGoodsList = new ArrayList<>();
        rewardGoodsList.add(new Goods(GoodsColor.RED));
        rewardGoodsList.add(new Goods(GoodsColor.BLUE));
        rewardGoodsList.add(new Goods(GoodsColor.GREEN));
        rewardGoodsList.add(new Goods(GoodsColor.YELLOW));

        smugglersCard.setGoodsList(rewardGoodsList);

        assertFalse(smugglersCard.getGoodsList().isEmpty());
        assertEquals(rewardGoodsList, smugglersCard.getGoodsList());
        assertEquals(rewardGoodsList.size(), smugglersCard.getGoodsList().size());
    }

    /**
     * Test that accept(CardVisitor) calls visit(this).
     */
    @Test
    void testAcceptCardVisitor() {
        CardVisitor visitor = mock(CardVisitor.class);
        smugglersCard.accept(visitor);
        verify(visitor).visit(smugglersCard);
    }

    /**
     * Test that accept(AttributeExtractorVisitor) calls visit(this).
     */
    @Test
    void testAcceptAttributeExtractorVisitor() {
        AttributeExtractorVisitor visitor = mock(AttributeExtractorVisitor.class);
        smugglersCard.accept(visitor);
        verify(visitor).visit(smugglersCard);
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        smugglersCard.accept(visitor);
        verify(visitor).visit(smugglersCard);
    }

    /**
     * Test getDTO().
     */
    @Test
    void testGetDTO() {
        smugglersCard.setName("testName");
        ArrayList<Goods> goodsList = new ArrayList<>();
        Goods good = new Goods(GoodsColor.GREEN);
        goodsList.add(good);
        smugglersCard.setGoodsList(goodsList);

        CardDTO cardDTO = smugglersCard.getDTO();
        SmugglersCardDTO dto = (SmugglersCardDTO) cardDTO;

        assertEquals("testName", dto.getName());
        assertNotNull(dto.getGoodsList());
        assertEquals(1, dto.getGoodsList().size());
        assertEquals(good, dto.getGoodsList().getFirst());
    }

}
