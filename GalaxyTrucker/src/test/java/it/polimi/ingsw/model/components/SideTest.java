package it.polimi.ingsw.model.components;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SideTest {
    Side side;

    @BeforeEach
    void setUp() {
        side = new Side();
    }

    /**
     * Test setter and getter.
     */
    @Test
    void testType() {
        side.setType(SideType.SMOOTH);
        assertEquals(SideType.SMOOTH, side.getType());
    }

    /**
     * Test connectorType.
     */
    @Test
    void testConnector() {
        side.setType(SideType.SINGLE_CONNECTOR);
        assertTrue(side.isConnector());
        side.setType(SideType.DOUBLE_CONNECTOR);
        assertTrue(side.isConnector());
        side.setType(SideType.UNIVERSAL_CONNECTOR);
        assertTrue(side.isConnector());
        side.setType(SideType.CANNON_HEAD);
        assertFalse(side.isConnector());
    }
}
