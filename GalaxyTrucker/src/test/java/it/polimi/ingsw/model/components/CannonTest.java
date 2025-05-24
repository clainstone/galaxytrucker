package it.polimi.ingsw.model.components;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Giosia Pacilli
 */

public class CannonTest {
    Cannon cannon;

    @BeforeEach
    public void setUp() {
        cannon = new Cannon(
                new Side(),
                new Side(),
                new Side(),
                new Side(),
                false);
    }

    @Test
    public void activateDeactivateTest() {
        cannon.activate();
        assertTrue(cannon.getIsActive());
        cannon.deactivate();
        assertFalse(cannon.getIsActive());
    }

    @Test
    public void setGetIsDoubleTest() {
        cannon.setIsDouble(true);
        assertTrue(cannon.getIsDouble());
        cannon.setIsDouble(false);
        assertFalse(cannon.getIsDouble());
    }

    @Test
    public void calculatePowerTest() {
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
}
