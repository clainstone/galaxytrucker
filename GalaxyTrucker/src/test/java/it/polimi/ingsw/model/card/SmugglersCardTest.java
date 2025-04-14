package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.Visitor;
import it.polimi.ingsw.model.others.Goods;
import it.polimi.ingsw.model.others.GoodsColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class SmugglersCardTest {
    private SmugglersCard smugglersCard;

    @BeforeEach
    public void setUp() {
        smugglersCard = new SmugglersCard();
    }

    @Test
    public void testSmugglersCard() {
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

    @Test
    public void testRewardGoodsList() {
        ArrayList<Goods> rewardGoodsList = new ArrayList<>();
        rewardGoodsList.add(new Goods(GoodsColor.RED));
        rewardGoodsList.add(new Goods(GoodsColor.BLUE));
        rewardGoodsList.add(new Goods(GoodsColor.GREEN));
        rewardGoodsList.add(new Goods(GoodsColor.YELLOW));

        smugglersCard.setRewardGoodsList(rewardGoodsList);

        assertFalse(smugglersCard.getRewardGoodsList().isEmpty());
        assertEquals(rewardGoodsList, smugglersCard.getRewardGoodsList());
        assertEquals(rewardGoodsList.size(), smugglersCard.getRewardGoodsList().size());
    }

    @Test
    public void testAcceptVisitor() {
        TestVisitor visitor = new TestVisitor();
        smugglersCard.accept(visitor);
        assertTrue(visitor.visited);
    }

    //Temp Visitor for Testing
    public static class TestVisitor extends Visitor {
        boolean visited = false;

        public TestVisitor() {
            super(null);
        }

        @Override
        public void visit(SmugglersCard card) {
            visited = true;
        }
    }
}
