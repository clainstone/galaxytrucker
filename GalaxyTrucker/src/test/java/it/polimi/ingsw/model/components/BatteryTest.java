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

public class BatteryTest {
    Battery battery;

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Test fillToMaxCharge.
     */
    @Test
    public void resetCharge() {
        battery.reset();
        assertFalse(battery.hasCharge());
        assertEquals(0, battery.getCurrentCharge());
    }

    @BeforeEach
    void setUp() {
        battery = new Battery(new Side(), new Side(), new Side(), new Side(), 2);
    }

    /**
     * Test initial max and current charge getters.
     */
    @Test
    void testCharge() {
        assertEquals(2, battery.getMaxCharge());
        assertEquals(2, battery.getCurrentCharge());
    }

    /**
     * Test consumeOneCharge decreases charge and flags.
     */
    @Test
    void consumeCharge() {
        battery.consumeOneCharge();
        assertEquals(1, battery.getCurrentCharge());
        assertTrue(battery.hasCharge());
        battery.consumeOneCharge();
        assertFalse(battery.isFull());
        assertFalse(battery.hasCharge());
        assertTrue(battery.isEmpty());
        battery.fillToMaxCharge();
        assertTrue(battery.hasCharge());
        assertTrue(battery.isFull());
    }

    /**
     * Test reset sets current charge to zero.
     */
    @Test
    void testReset() {
        battery.reset();
        assertEquals(0, battery.getCurrentCharge());
        assertFalse(battery.hasCharge());
        assertTrue(battery.isEmpty());
    }

    /**
     * Test clone.
     */
    @Test
    void testClone() {
        battery.consumeOneCharge();
        Battery copy = battery.clone();
        assertNotSame(battery, copy);
        assertEquals(battery.getMaxCharge(), copy.getMaxCharge());
        assertEquals(battery.getCurrentCharge(), copy.getCurrentCharge());
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        battery.accept(visitor);
        verify(visitor).visit(battery);
    }
}
