package it.polimi.ingsw.model.Ship;

import it.polimi.ingsw.model.components.Cannon;
import it.polimi.ingsw.model.components.Side;
import it.polimi.ingsw.utils.MyLock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ShipDiscardTest {
    private ShipDiscard shipDiscard;

    @BeforeEach
    public void setUp() {
        shipDiscard = new ShipDiscard(new MyLock());
    }

    @Test
    public void testComponents() {
        assertEquals(0, shipDiscard.getNumOfComponents());

        Cannon cannon1 = new Cannon(new Side(), new Side(), new Side(), new Side(), false);
        Cannon cannon2 = new Cannon(new Side(), new Side(), new Side(), new Side(), false);
        shipDiscard.addComponent(cannon1);
        assertEquals(1, shipDiscard.getNumOfComponents());

        shipDiscard.addComponent(cannon2);
        assertEquals(2, shipDiscard.getNumOfComponents());

        assertTrue(shipDiscard.isFull());
        shipDiscard.removeComponent(0);
        assertEquals(1, shipDiscard.getNumOfComponents());
        shipDiscard.removeComponent(0);
        assertEquals(0, shipDiscard.getNumOfComponents());
        assertTrue(shipDiscard.isEmpty());
    }
}
