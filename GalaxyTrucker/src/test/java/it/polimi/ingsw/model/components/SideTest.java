package it.polimi.ingsw.model.components;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SideTest {
    Side side;

    @BeforeEach
    public void setUp() {
        side = new Side();
    }

    @Test
    public void testSide() {
        side.setType(SideType.SMOOTH);
        assertEquals(SideType.SMOOTH, side.getType());
        side.setExposed(true);
        assertTrue(side.isExposed());
        side.setExposed(false);
        assertFalse(side.isExposed());
    }
}
