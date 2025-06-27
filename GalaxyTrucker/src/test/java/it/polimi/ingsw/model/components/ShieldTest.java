package it.polimi.ingsw.model.components;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.model.Card.Direction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class ShieldTest {
    Shield shield;

    @BeforeEach
    void setUp() {
        shield = new Shield(new Side(), new Side(), new Side(), new Side());
    }

    /**
     * Test that activate() and deactivate().
     */
    @Test
    void testActivate() {
        shield.activate();
        assertTrue(shield.isActive());
        shield.deactivate();
        assertFalse(shield.isActive());
    }

    /**
     * Test setter and getter for protected directions list.
     */
    @Test
    void testProtectedDirections() {
        ArrayList<Direction> directions = new ArrayList<>();
        directions.add(Direction.TOP);
        directions.add(Direction.RIGHT);
        shield.setProtectedDirections(directions);

        assertEquals(2, shield.getProtectedDirections().size());
        assertTrue(shield.getProtectedDirections().contains(Direction.TOP));
        assertTrue(shield.getProtectedDirections().contains(Direction.RIGHT));
        assertFalse(shield.getProtectedDirections().contains(Direction.BOTTOM));
    }

    /**
     * Test rotate(CLOCKWISE) updates protected directions correctly.
     */
    @Test
    void testRotateClockwise() {
        ArrayList<Direction> Clockwise = new ArrayList<>();
        Clockwise.add(Direction.TOP); //TOP -> RIGHT
        Clockwise.add(Direction.LEFT); //LEFT -> TOP
        shield.setProtectedDirections(Clockwise);
        assertEquals(2, shield.getProtectedDirections().size());
        assertTrue(shield.getProtectedDirections().contains(Direction.TOP));
        assertTrue(shield.getProtectedDirections().contains(Direction.LEFT));

        shield.rotate(RotateDirection.CLOCKWISE);

        assertTrue(shield.getProtectedDirections().contains(Direction.TOP));
        assertTrue(shield.getProtectedDirections().contains(Direction.RIGHT));
        assertFalse(shield.getProtectedDirections().contains(Direction.BOTTOM));
        assertFalse(shield.getProtectedDirections().contains(Direction.LEFT));
    }

    /**
     * Test rotate(COUNTERCLOCKWISE) updates protected directions correctly.
     */
    @Test
    void testRotateCounterclockwise() {
        ArrayList<Direction> Counterclockwise = new ArrayList<>();
        Counterclockwise.add(Direction.TOP); //TOP -> LEFT
        Counterclockwise.add(Direction.LEFT); //LEFT -> BOTTOM
        shield.setProtectedDirections(Counterclockwise);
        assertEquals(2, shield.getProtectedDirections().size());
        assertTrue(shield.getProtectedDirections().contains(Direction.TOP));
        assertTrue(shield.getProtectedDirections().contains(Direction.LEFT));

        shield.rotate(RotateDirection.COUNTERCLOCKWISE);

        assertTrue(shield.getProtectedDirections().contains(Direction.LEFT));
        assertTrue(shield.getProtectedDirections().contains(Direction.BOTTOM));
        assertFalse(shield.getProtectedDirections().contains(Direction.TOP));
        assertFalse(shield.getProtectedDirections().contains(Direction.RIGHT));
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        shield.accept(visitor);
        verify(visitor).visit(shield);
    }
}
