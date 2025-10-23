package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.dto.dto.Card.PenaltyDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class PenaltyTest {
    Penalty penalty;

/*================================PUBBLIC METHODS AREA==================================*/
    @BeforeEach
    public void setUp() {
        penalty = new Penalty();
    }

    /**
     * Test that setter and getter for penalty type work correctly.
     */
    @Test
    public void testPenaltyType() {
        penalty.setType(PenaltyType.CREW);
        assertEquals(PenaltyType.CREW, penalty.getType());
    }

    /**
     * Test that setter and getter for lost items optional work correctly.
     */
    @Test
    public void testLostItems() {
        penalty.setLostItems(3);
        assertFalse(penalty.getLostItems().isEmpty());
        assertEquals(3, penalty.getLostItems().get());
    }

    /**
     * Test that setter and getter for number of shots optional work correctly.
     */
    @Test
    public void testNumOfShots() {
        penalty.setNumOfShots(2);
        assertTrue(penalty.getNumOfShots().isPresent());
        assertEquals(2, penalty.getNumOfShots().get());
    }

    /**
     * Test that setter and getter for shots list work correctly.
     */
    @Test
    public void testCannonFire() {
        ArrayList<CannonFire> cannons = new ArrayList<>();
        cannons.add(new CannonFire(Direction.TOP, Size.SMALL));
        assertEquals(1, cannons.size());
        cannons.add(new CannonFire(Direction.LEFT, Size.BIG));
        assertEquals(2, cannons.size());

        penalty.setShotsList(cannons);

        assertFalse(penalty.getShotsList().isEmpty());
        assertEquals(2, penalty.getShotsList().size());
        assertEquals(Direction.TOP, penalty.getShotsList().getFirst().getDirection());
        assertEquals(Size.SMALL, penalty.getShotsList().getFirst().getSize());
    }

    /**
     * Test getDTO().
     */
    @Test
    void testGetDTO() {
        penalty.setType(PenaltyType.DAYS);
        penalty.setLostItems(5);
        penalty.setNumOfShots(4);
        ArrayList<CannonFire> cannons = new ArrayList<>();
        cannons.add(new CannonFire(Direction.RIGHT, Size.BIG));
        penalty.setShotsList(cannons);

        PenaltyDTO dto = penalty.getDTO();
        assertEquals(PenaltyType.DAYS, dto.getType());
        assertEquals(5, dto.getLostItems());
        assertEquals(4, dto.getNumOfShots());
        assertNotNull(dto.getShotsList());
        assertEquals(1, dto.getShotsList().size());
        assertEquals(Direction.RIGHT, dto.getShotsList().getFirst().getDirection());
    }

    /**
     * Test toString().
     */
    @Test
    void testToString() {
        penalty.setType(PenaltyType.GOODS);
        String str = penalty.toString();
        assertEquals("GOODS", str);
    }

    /**
     * Test equals().
     */
    @Test
    void testEquals() {
        penalty.setType(PenaltyType.CREW);
        penalty.setLostItems(1);
        penalty.setNumOfShots(1);
        ArrayList<CannonFire> cannons = new ArrayList<>();
        cannons.add(new CannonFire(Direction.BOTTOM, Size.SMALL));
        penalty.setShotsList(cannons);

        Penalty same = new Penalty();
        same.setType(PenaltyType.CREW);
        same.setLostItems(1);
        same.setNumOfShots(1);
        same.setShotsList(cannons);

        assertEquals(penalty, penalty);
        assertEquals(penalty, same);
        assertEquals(same, penalty);
        assertNotEquals(penalty, null);
        assertNotEquals(penalty, "error");

        Penalty different = new Penalty();
        different.setType(PenaltyType.DAYS);
        different.setLostItems(1);
        different.setNumOfShots(1);
        different.setShotsList(cannons);
        assertNotEquals(penalty, different);

        Penalty diffList = new Penalty();
        diffList.setType(PenaltyType.CREW);
        diffList.setLostItems(1);
        diffList.setNumOfShots(1);
        diffList.setShotsList(new ArrayList<>());
        assertNotEquals(penalty, diffList);
    }
}
