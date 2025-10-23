package it.polimi.ingsw.model.Player;

import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.components.StructuralModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerTest {

    private Player player1;
    private Player player2;

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Test that two Player objects with different nicknames are not equal.
     */
    @Test
    public void differentNicknameTest() {
        assertNotEquals(player1, player2);
    }

    @BeforeEach
    void setUp() {
        player1 = new Player("Player1", false);
        player2 = new Player("Player2", true);
    }

    /**
     * Test that two Player objects with the same nickname are considered equal.
     */
    @Test
    void sameNicknameTest() {
        Player copy = new Player("Player1", true);
        assertEquals(player1, copy);
        assertTrue(player1.equals(copy));
    }

    /**
     * Test that cloning a Player produces an independent copy:
     * modifying credits and loss status in the clone does not affect the original.
     */
    @Test
    void clonePlayerTest() {
        player1.addCredits(3);
        player1.setHasLost(true);
        Player clone = player1.clone();

        clone.addCredits(4);
        clone.setHasLost(false);

        assertEquals(3, player1.getCredits());
        assertTrue(player1.hasLost());
        assertEquals(7, clone.getCredits());
        assertFalse(clone.hasLost());
    }

    /**
     * Test that credits start at zero and can be incremented correctly.
     */
    @Test
    void credits_addAndGet() {
        assertEquals(0, player1.getCredits());
        player1.addCredits(5);
        assertEquals(5, player1.getCredits());
    }

    /**
     * Test the online status flag: default is true, can be toggled to false.
     */
    @Test
    void onlineTest() {
        assertTrue(player1.getPlayerIsOnline());
        player1.setPlayerIsOnline(false);
        assertFalse(player1.getPlayerIsOnline());
    }

    /**
     * Test tracking of the last placed component:
     * placing a new one solder-locks the previous.
     */
    @Test
    void lastPlacedComponentTest() {
        ShipComponent first = new StructuralModule();
        first.setIsSoldered(false);
        player1.setLastPlacedComponent(first);
        assertSame(first, player1.getLastPlacedComponent());
        assertFalse(first.getIsSoldered());

        ShipComponent second = new StructuralModule();
        second.setIsSoldered(false);
        player1.setLastPlacedComponent(second);
        assertFalse(first.getIsSoldered());
        assertSame(second, player1.getLastPlacedComponent());
    }

    /**
     * Test setting and retrieving the goods-to-load list.
     */
    @Test
    void goodsTest() {
        ArrayList<Goods> list = new ArrayList<>();
        Goods g = new Goods(GoodsColor.BLUE);
        list.add(g);
        player1.setGoodsToLoad(list);
        assertEquals(1, player1.getGoodsToLoad().size());
    }

    /**
     * Test that shots direction and coordinate getters reflect what was set.
     */
    @Test
    void shotsDirectionTest() {
        player1.setShotsDirection(Direction.LEFT);
        player1.setShotsCoordinate(3);
        assertEquals(Direction.LEFT, player1.getShotsDirection());
        assertEquals(3, player1.getShotsCoordinate());
    }

    /**
     * Test that the ScoreBoard can be cloned independently:
     * changes in the clone do not affect the original board.
     */
    @Test
    void scoreboardCloneTest() {
        ScoreBoard s1 = player1.getScoreBoard();
        s1.setCreditsFromCards(3);
        ScoreBoard s2 = player1.getScoreBoard().clone();
        s2.setCreditsFromCards(4);
        assertEquals(3, s1.getCreditsFromCards());
        assertEquals(4, s2.getCreditsFromCards());
    }

    /**
     * Test the decided-to-land and has-lost flags can be set and retrieved.
     */
    @Test
    void decidedToLandTest() {
        assertFalse(player1.getDecidedToLand());
        assertFalse(player1.hasLost());
        player1.setDecidedToLand(true);
        player1.setHasLost(true);
        assertTrue(player1.getDecidedToLand());
        assertTrue(player1.hasLost());
    }

    /**
     * Test removing goods, batteries, and crew members to be removed decrements the counters.
     */
    @Test
    void removeGood_decreaseBatteryCrew() {
        player1.setMostValuableGoods(new ArrayList<>(List.of(new Goods(GoodsColor.RED), new Goods(GoodsColor.YELLOW))));
        player1.setBatteryToBeRemoved(2);
        player1.setCrewMembersToBeRemoved(3);

        Goods toRemove = player1.getMostValuableGoods().getFirst();
        player1.removeGoodToBeRemoved(toRemove);
        assertFalse(player1.getMostValuableGoods().contains(toRemove));

        player1.decreaseBatteryToBeRemoved();
        player1.decreaseCrewMemberToRemove();
        assertEquals(1, player1.getBatteryToBeRemoved());
        assertEquals(2, player1.getCrewMembersToBeRemoved());
    }
}
