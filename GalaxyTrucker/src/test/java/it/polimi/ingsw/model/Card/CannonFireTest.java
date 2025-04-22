package it.polimi.ingsw.model.Card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Giosia Pacilli
 */
public class CannonFireTest {
    CannonFire cannonFire;

    @BeforeEach
    public void setUp() {
        cannonFire = new CannonFire();
    }

    @Test
    public void cannonSizeTest() {
        cannonFire.setSize(Size.SMALL);
        assertEquals(Size.SMALL, cannonFire.getSize());
        cannonFire.setSize(Size.BIG);
        assertEquals(Size.BIG, cannonFire.getSize());
    }

    @Test
    public void cannonDirectionTest() {
        cannonFire.setDirection(Direction.RIGHT);
        assertEquals(Direction.RIGHT, cannonFire.getDirection());
        cannonFire.setDirection(Direction.LEFT);
        assertEquals(Direction.LEFT, cannonFire.getDirection());
        cannonFire.setDirection(Direction.BOTTOM);
        assertEquals(Direction.BOTTOM, cannonFire.getDirection());
        cannonFire.setDirection(Direction.TOP);
        assertEquals(Direction.TOP, cannonFire.getDirection());
    }
}
