package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.components.Cannon;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class PenaltyTest {
    Penalty penalty;

    @BeforeEach
    public void setUp() {
        penalty = new Penalty();
    }

    @Test
    public void testPenaltyType() {
        penalty.setType(PenaltyType.CREW);
        assertEquals(PenaltyType.CREW, penalty.getType());
    }

    @Test
    public void testLostItems() {
        penalty.setLostItems(3);
        assertFalse(penalty.getLostItems().isEmpty());
        assertEquals(3, penalty.getLostItems().get());
    }

    @Test
    public void testNumOfShots() {
        penalty.setNumOfShots(2);
        assertTrue(penalty.getNumOfShots().isPresent());
        assertEquals(2, penalty.getNumOfShots().get());
    }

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
}
