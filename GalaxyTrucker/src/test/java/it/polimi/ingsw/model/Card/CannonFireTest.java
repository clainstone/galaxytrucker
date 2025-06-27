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
    void setUp() {
        cannonFire = new CannonFire();
    }

    /**
     * Test setting and getting the size.
     */
    @Test
    void cannonSizeTest() {
        cannonFire.setSize(Size.SMALL);
        assertEquals(Size.SMALL, cannonFire.getSize());
        cannonFire.setSize(Size.BIG);
        assertEquals(Size.BIG, cannonFire.getSize());
    }

    /**
     * Test setting and getting the direction.
     */
    @Test
    void cannonDirectionTest() {
        cannonFire.setDirection(Direction.RIGHT);
        assertEquals(Direction.RIGHT, cannonFire.getDirection());
        cannonFire.setDirection(Direction.LEFT);
        assertEquals(Direction.LEFT, cannonFire.getDirection());
        cannonFire.setDirection(Direction.BOTTOM);
        assertEquals(Direction.BOTTOM, cannonFire.getDirection());
        cannonFire.setDirection(Direction.TOP);
        assertEquals(Direction.TOP, cannonFire.getDirection());
    }

    /**
     * Constructor Test.
     */
    @Test
    void parameterizedConstructor_InitializesFields() {
        CannonFire cannon = new CannonFire(Direction.BOTTOM, Size.SMALL);
        assertEquals(Direction.BOTTOM, cannon.getDirection());
        assertEquals(Size.SMALL, cannon.getSize());
    }

    /**
     * toString should include both direction and size.
     */
    @Test
    void toString_FormatsCorrectly() {
        cannonFire.setDirection(Direction.RIGHT);
        cannonFire.setSize(Size.BIG);
        String toStr = cannonFire.toString();
        assertTrue(toStr.contains("RIGHT"));
        assertTrue(toStr.contains("BIG"));
        assertTrue(toStr.startsWith("CannonFire:"));
    }

    /**
     * equals testing.
     */
    @Test
    void equals_VariousScenarios() {
        CannonFire a = new CannonFire(Direction.TOP, Size.SMALL);
        CannonFire b = new CannonFire(Direction.TOP, Size.SMALL);
        CannonFire c = new CannonFire(Direction.BOTTOM, Size.SMALL);
        CannonFire d = new CannonFire(Direction.TOP, Size.SMALL);

        assertEquals(a, a);
        assertTrue(a.equals(b) && b.equals(a));
        assertTrue(a.equals(b) && b.equals(d) && a.equals(d));
        assertNotEquals(a, c);
        assertNotEquals(null, a);
        assertNotEquals("error", a);
    }
}
