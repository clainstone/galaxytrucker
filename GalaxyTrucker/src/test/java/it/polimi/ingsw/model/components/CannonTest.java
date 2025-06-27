package it.polimi.ingsw.model.components;

import it.polimi.ingsw.client.tui.PrintVisitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Giosia Pacilli
 */

public class CannonTest {
    Cannon cannon;

    @BeforeEach
    void setUp() {
        cannon = new Cannon(new Side(), new Side(), new Side(), new Side(), false);
    }

    /**
     * Test activate() and deactivate().
     */
    @Test
    void activateDeactivateTest() {
        cannon.activate();
        assertTrue(cannon.getIsActive());
        cannon.deactivate();
        assertFalse(cannon.getIsActive());
    }

    /**
     * Test setIsDouble().
     */
    @Test
    void setIsDoubleTest() {
        cannon.setIsDouble(true);
        assertTrue(cannon.isDouble());
        cannon.setIsDouble(false);
        assertFalse(cannon.isDouble());
    }

    /**
     * Test calculateFirepower().
     */
    @Test
    void calculatePowerTest() {
        cannon.setNorth(new Side(SideType.CANNON_HEAD));
        cannon.setIsDouble(true);
        assertEquals(2, cannon.calculateFirepower());

        cannon.setNorth(new Side(SideType.SINGLE_CONNECTOR));
        cannon.setIsDouble(true);
        assertEquals(1, cannon.calculateFirepower());

        cannon.setNorth(new Side(SideType.CANNON_HEAD));
        cannon.setIsDouble(false);
        assertEquals(1, cannon.calculateFirepower());

        cannon.setNorth(new Side(SideType.SINGLE_CONNECTOR));
        cannon.setIsDouble(false);
        assertEquals(0.5, cannon.calculateFirepower());
    }

    /**
     * Test clone().
     */
    @Test
    void cloneTest() {
        cannon.activate();
        cannon.setIsDouble(true);
        Cannon copy = cannon.clone();
        assertNotSame(cannon, copy);
        assertEquals(cannon.getIsActive(), copy.getIsActive());
        assertEquals(cannon.isDouble(), copy.isDouble());
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void acceptPrintVisitorTest() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        cannon.accept(visitor);
        verify(visitor).visit(cannon);
    }
}
