package it.polimi.ingsw.model.components;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Giosia Pacilli, Pietro Pallotta
 */

public class BatteryTest {
    Battery battery;

    @BeforeEach
    public void setUp() {
        battery = new Battery(
                new Side(),
                new Side(),
                new Side(),
                new Side(),
                2);
    }

    @Test
    public void testCharge() {
        assertEquals(2, battery.getMaxCharge());
        assertEquals(2, battery.getCurrentCharge());
    }


    @Test
    public void consumeCharge() {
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

    @Test
    public void resetCharge() {
        battery.reset();
        assertFalse(battery.hasCharge());
        assertEquals(0, battery.getCurrentCharge());
    }

}
