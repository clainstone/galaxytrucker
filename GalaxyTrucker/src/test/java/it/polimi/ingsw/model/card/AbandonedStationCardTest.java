package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.Visitor;
import it.polimi.ingsw.model.others.Goods;
import it.polimi.ingsw.model.others.GoodsColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Giosia Pacilli
 */

public class AbandonedStationCardTest {
    private AbandonedStationCard abandonedStationCard;

    @BeforeEach
    public void setUp() {
        abandonedStationCard = new AbandonedStationCard();
    }

    @Test
    public void testAbandonedStationCard() {
        abandonedStationCard.setLostDays(2);
        assertTrue(abandonedStationCard.getLostDays().isPresent());
        assertEquals(2, abandonedStationCard.getLostDays().get());

        abandonedStationCard.setGainedCredits(3);
        assertTrue(abandonedStationCard.getGainedCredits().isPresent());
        assertEquals(3, abandonedStationCard.getGainedCredits().get());

        abandonedStationCard.setRequiredCrewMembers(1);
        assertTrue(abandonedStationCard.getRequiredCrewMembers().isPresent());
        assertEquals(1, abandonedStationCard.getRequiredCrewMembers().get());

        abandonedStationCard.setLostCrewMembers(2);
        assertTrue(abandonedStationCard.getLostCrewMembers().isPresent());
        assertEquals(2, abandonedStationCard.getLostCrewMembers().get());
    }

    @Test
    public void testGoodsList() {
        ArrayList<Goods> goodsList = new ArrayList<>();
        goodsList.add(new Goods(GoodsColor.RED));
        goodsList.add(new Goods(GoodsColor.BLUE));
        goodsList.add(new Goods(GoodsColor.GREEN));
        goodsList.add(new Goods(GoodsColor.YELLOW));

        abandonedStationCard.setGoodsList(goodsList);

        assertFalse(abandonedStationCard.getGoodsList().isEmpty());
        assertEquals(4, abandonedStationCard.getGoodsList().size());
        assertEquals(GoodsColor.RED, abandonedStationCard.getGoodsList().getFirst().getColor());
        assertEquals(GoodsColor.YELLOW, abandonedStationCard.getGoodsList().get(3).getColor());
    }

    @Test
    public void testAcceptVisitor() {
        TestVisitor visitor = new TestVisitor();
        abandonedStationCard.accept(visitor);
        assertTrue(visitor.visited);
    }

    //Temp Visitor for Testing

    public static class TestVisitor extends Visitor {
        boolean visited = false;

        public TestVisitor() {
            super(null);
        }

        @Override
        public void visit(AbandonedStationCard card) {
            visited = true;
        }
    }
}

