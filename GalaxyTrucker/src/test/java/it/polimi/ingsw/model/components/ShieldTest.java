package it.polimi.ingsw.model.components;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ShieldTest {
    Shield shield;

    @BeforeEach
    void setUp() {
        shield = new Shield(new Side(), new Side(), new Side(), new Side());
    }

    @Test
    public void testActivate() {
        shield.activate();
        assertTrue(shield.isActive());
        shield.deactivate();
        assertFalse(shield.isActive());
    }
}
