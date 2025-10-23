package it.polimi.ingsw.model.Ship;

import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.components.Cannon;
import it.polimi.ingsw.model.components.Side;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ShipDiscardTest {
    private ShipDiscard shipDiscard;

/*================================PUBBLIC METHODS AREA==================================*/
    @BeforeEach
    public void setUp() {
        shipDiscard = new ShipDiscard();
    }

    /**
     * Verifies an emptyDiscard.
     */
    @Test
    public void emptyDiscard_initiallyEmpty() {
        assertEquals(0, shipDiscard.getNumOfComponents());
        assertTrue(shipDiscard.isEmpty());
        assertFalse(shipDiscard.isFull());
    }

    /**
     * Ensures that adding components increments the count correctly.
     */
    @Test
    public void addComponent_increasesCount() {
        Cannon c1 = new Cannon(new Side(), new Side(), new Side(), new Side(), false);
        shipDiscard.addComponent(c1);
        assertEquals(1, shipDiscard.getNumOfComponents());
        assertFalse(shipDiscard.isEmpty());

        Cannon c2 = new Cannon(new Side(), new Side(), new Side(), new Side(), false);
        shipDiscard.addComponent(c2);
        assertEquals(2, shipDiscard.getNumOfComponents());
        assertTrue(shipDiscard.isFull());
    }

    /**
     * Verifies that attempting to remove a component by a non-existent ID.
     */
    @Test
    public void removeComponent_invalidId() {
        InvalidIndexException e = assertThrows(InvalidIndexException.class, () -> shipDiscard.removeComponent("error"));
        assertTrue(e.getMessage().contains("doesn't exists"));
    }
}
