package it.polimi.ingsw.model.Ship;

import it.polimi.ingsw.model.components.Cannon;
import it.polimi.ingsw.model.components.Side;
import it.polimi.ingsw.utils.MyLock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.locks.ReentrantLock;

import static org.junit.jupiter.api.Assertions.*;

public class ShipDiscartTest {
    private ShipDiscart shipDiscart;

    @BeforeEach
    public void setUp() {
        shipDiscart = new ShipDiscart(new MyLock());
    }

    @Test
    public void testComponents() {
        assertEquals(0, shipDiscart.getNumOfComponents());

        Cannon cannon1 = new Cannon(new Side(), new Side(), new Side(), new Side(), false);
        Cannon cannon2 = new Cannon(new Side(), new Side(), new Side(), new Side(), false);
        shipDiscart.addComponent(cannon1);
        assertEquals(1, shipDiscart.getNumOfComponents());

        shipDiscart.addComponent(cannon2);
        assertEquals(2, shipDiscart.getNumOfComponents());

        assertTrue(shipDiscart.isFull());
        shipDiscart.removeComponent(0);
        assertEquals(1, shipDiscart.getNumOfComponents());
        shipDiscart.removeComponent(0);
        assertEquals(0, shipDiscart.getNumOfComponents());
        assertTrue(shipDiscart.isEmpty());
    }
}
